`t1AndT2` 里逻辑可以拆成下面几步（`window=0`，只看步级时间和 `TotpClockTolerance`）：

```97:106:lind-algorithm-framework/src/test/java/com/lind/algorithm/otp/TotpServerToServerTest.java
	void t1AndT2() throws UnsupportedEncodingException, InterruptedException {
		byte[] secret = "abc123".getBytes("utf-8");
		Totp totp = new Totp(secret, 6, 30, HmacAlgorithm.SHA1, 0, TotpClockTolerance.symmetric(5));
		String code = totp.now();
		Thread.sleep(9000);
		Totp server = new Totp(secret, 6, 30, HmacAlgorithm.SHA1, 0, new TotpClockTolerance(8, 3));
		assertTrue(server.verify(code));
	}
```

## 结论（sleep 9 秒后）

| 情况 | `verify` |
|------|----------|
| **多数运行时刻** | **`true`** |
| **踩到 30s 步边界** | 可能 **`false`** |

## 为什么

1. **`code = totp.now()`**  
   用当前墙钟时间 \(T_0\) 算出时间步 \(G = \lfloor T_0 / 30s \rfloor\)，生成该步的 TOTP。  
   客户端上的 `TotpClockTolerance.symmetric(5)` **只参与校验**，不影响生成。

2. **`Thread.sleep(9000)`**  
   真实过去 9 秒；没有共享测试时钟，服务端校验时刻约为 \(T_0 + 9000\text{ms}\)。

3. **服务端 `TotpClockTolerance(8, 3)`**
    - 向后 8 秒：校验区间最早到 \(T_0 + 9s - 8s = T_0 + 1s\)
    - 向前 3 秒：最晚到 \(T_0 + 9s + 3s\)
    - 把这区间内覆盖到的**所有时间步**都拿来和 `code` 比对（`window=0` 时不再额外 ±1 步）。

4. **9 秒通常仍在同一个 30s 步里**  
   若生成与校验都在同一步 \(G\)，或校验落在下一步但 **「往回 8 秒」仍能覆盖到步 \(G\)**（生成点在步内偏后、例如 ≥21s 时，9 秒后跨入下一步也常见仍包含 \(G\)），则 **`true`**。

5. **何时变 `false`**  
   在**当前 30s 步的最后约 1 秒内**生成码，sleep 9s 后已进入**下一步**，且 \(T_0+1s\) 已不在上一时间步 → 可接受步只剩新步，旧 `code` 对不上 → **`false`**。

## 和注释的关系

注释写「客户端慢 8 秒」，但这段测试**没有**两个不同步的时钟：只是先取码、再睡 9s，等于「码在 9 秒前产生，用现在时间验」。  
若真模拟客户端慢 8 秒，应让**客户端** `generateAt(now-8000)`，**服务端**用 `now`，并共用同一套容差配置。

## 自检方式

在 `sleep` 前后打印时间步会更直观：

```java
long t0 = System.currentTimeMillis();
String code = totp.now();
Thread.sleep(9000);
long t1 = System.currentTimeMillis();
Totp server = new Totp(secret, 6, 30, HmacAlgorithm.SHA1, 0, new TotpClockTolerance(8, 3));
// server.timeStep(t1 - 8000) .. server.timeStep(t0) 是否包含生成 code 的那一步
```

**一句话：** sleep 9s 后，在你现在这类写法下 **断言多半是 `true`**；只有生成时刻紧贴 30s 步尾部时才可能变 `false`。若要稳定可重复，固定 `AtomicLong` 时钟或 `generateAt` 显式偏差，不要用裸 `sleep` + 墙钟边界碰运气。

## 为什么不建议用sleep

## 推荐做法：可注入时钟（`AtomicLong` + `LongSupplier`）

不要用 `Thread.sleep(9000)` 模拟「客户端慢 9 秒」。sleep 依赖墙钟，且若落在 30s 步边界附近，同一断言会时而通过时而失败。

**更合适的测法**（与 `OtpTest.totpClockToleranceAcceptsCrossStepWithinSeconds`、`totpAsymmetricToleranceBackwardVsForward` 一致）：

1. **客户端、服务端各用一个 `AtomicLong`**（或 B 端验码前 `clock.addAndGet(9000)`），通过 `Totp(..., clock::get)` 注入。
2. **把时间差写成毫秒**：`serverClock = clientEpoch + 9_000L`，语义是「服务端比客户端快 9 秒」。
3. **跨步场景要刻意构造**：若 `T` 与 `T+9s` 仍在**同一步**内，`window=0` 时即使用很小的容差也可能验过——这是同一步上的碰撞，不是容差在起作用。应把客户端放在步末尾（例如 `28_000L`），再 +9s 让服务端进入下一步，才能测「秒级 backward 能否拉回上一时间步」。

`TotpServerToServerTest` 里原先的 `t1AndT2` 已改成 `clientNineSecondsBehindServerWithinBackwardTolerance`：正例 `TotpClockTolerance(8, 3)`，负例 `(2, 3)`，毫秒级、可重复。

测 `TotpServiceAuthenticator` 时，A/B **共用一个 `AtomicLong`**，在 B 验码前 `clock.addAndGet(9_000)` 即可，仍不必 sleep。

若你希望负例换成「慢 12s + symmetric(5)」之类，可以说一下我帮你补一条用例。