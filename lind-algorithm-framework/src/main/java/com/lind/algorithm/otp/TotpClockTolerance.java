package com.lind.algorithm.otp;

import java.util.Objects;

/**
 * TOTP 校验时的时钟容差：以<strong>秒</strong>表示允许客户端时钟相对服务端的偏差。
 * <p>
 * 与 {@link Totp} 的 {@code window}（按<strong>时间步</strong>加减）叠加：验证时会取两者覆盖到的 全部时间步。典型配置：30
 * 秒步长 + {@code symmetric(5)} 表示在步长边界附近多容忍约 5 秒。
 */
public record TotpClockTolerance(long backwardSeconds, long forwardSeconds) {

	/** 常见默认：前后各 5 秒（与 NTP 轻微偏差、网络延迟场景）。 */
	public static final TotpClockTolerance DEFAULT = symmetric(5);

	public TotpClockTolerance {
		if (backwardSeconds < 0 || forwardSeconds < 0) {
			throw new IllegalArgumentException("backwardSeconds and forwardSeconds must be >= 0");
		}
	}

	/** 前后对称容差（秒）。 */
	public static TotpClockTolerance symmetric(long seconds) {
		return new TotpClockTolerance(seconds, seconds);
	}

	/** 无额外秒级容差（仅依赖步级 {@code window}）。 */
	public static TotpClockTolerance none() {
		return new TotpClockTolerance(0, 0);
	}

	public long backwardMillis() {
		return backwardSeconds * 1000L;
	}

	public long forwardMillis() {
		return forwardSeconds * 1000L;
	}

	public boolean isZero() {
		return backwardSeconds == 0 && forwardSeconds == 0;
	}

	@Override
	public String toString() {
		return "TotpClockTolerance{backward=" + backwardSeconds + "s, forward=" + forwardSeconds + "s}";
	}

}