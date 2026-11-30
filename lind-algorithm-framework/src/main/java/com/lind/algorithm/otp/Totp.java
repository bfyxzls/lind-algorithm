package com.lind.algorithm.otp;

import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

/**
 * TOTP（Time-Based One-Time Password，RFC 6238）：将时间步作为 HOTP 计数器。
 * <p>
 * 验证采用<strong>滑动窗口</strong>：当前时间步为 {@code T} 时，接受 {@code [T - window, T + window]}
 * 内任一时间步生成的验证码；并可叠加 {@link TotpClockTolerance}，按<strong>秒</strong>
 * 向前/向后再扩展可接受的时间步区间（时钟轻微偏差、跨步边界）。
 * </p>
 * 默认：30 秒步长、6 位数字、HMAC-SHA1、窗口 {@code 1}、秒级容差 {@link TotpClockTolerance#DEFAULT} （前后各 5
 * 秒）。
 */
public final class Totp {

	public static final int DEFAULT_DIGITS = 6;

	public static final long DEFAULT_PERIOD_SECONDS = 30L;

	/** 默认滑动窗口：当前步 ±1。 */
	public static final int DEFAULT_WINDOW = 1;

	private final Hotp hotp;

	private final long periodMillis;

	private final LongSupplier clockMillis;

	private final TotpClockTolerance clockTolerance;

	public Totp(byte[] secret) {
		this(secret, DEFAULT_DIGITS, DEFAULT_PERIOD_SECONDS, HmacAlgorithm.SHA1, DEFAULT_WINDOW,
				TotpClockTolerance.DEFAULT, System::currentTimeMillis);
	}

	public Totp(byte[] secret, int digits, long periodSeconds, int window) {
		this(secret, digits, periodSeconds, HmacAlgorithm.SHA1, window, TotpClockTolerance.none(),
				System::currentTimeMillis);
	}

	public Totp(byte[] secret, int digits, long periodSeconds, HmacAlgorithm algorithm, int window) {
		this(secret, digits, periodSeconds, algorithm, window, TotpClockTolerance.none(), System::currentTimeMillis);
	}

	/**
	 * 带秒级时钟容差（向前 / 向后若干秒），与 {@code window} 步级窗口在验证时一并生效。
	 */
	public Totp(byte[] secret, int digits, long periodSeconds, HmacAlgorithm algorithm, int window,
			TotpClockTolerance clockTolerance) {
		this(secret, digits, periodSeconds, algorithm, window, clockTolerance, System::currentTimeMillis);
	}

	/** 测试 / 可注入时钟：无秒级容差。 */
	Totp(byte[] secret, int digits, long periodSeconds, HmacAlgorithm algorithm, int window, LongSupplier clockMillis) {
		this(secret, digits, periodSeconds, algorithm, window, TotpClockTolerance.none(), clockMillis);
	}

	Totp(byte[] secret, int digits, long periodSeconds, HmacAlgorithm algorithm, int window,
			TotpClockTolerance clockTolerance, LongSupplier clockMillis) {
		if (periodSeconds <= 0) {
			throw new IllegalArgumentException("periodSeconds must be > 0");
		}
		Objects.requireNonNull(clockTolerance, "clockTolerance");
		Objects.requireNonNull(clockMillis, "clockMillis");
		this.hotp = new Hotp(secret, digits, algorithm, window);
		this.periodMillis = TimeUnit.SECONDS.toMillis(periodSeconds);
		this.clockMillis = clockMillis;
		this.clockTolerance = clockTolerance;
	}

	public static Totp fromBase32Secret(String base32Secret) {
		return fromBase32Secret(base32Secret, DEFAULT_DIGITS, DEFAULT_PERIOD_SECONDS, HmacAlgorithm.SHA1,
				DEFAULT_WINDOW, TotpClockTolerance.DEFAULT);
	}

	public static Totp fromBase32Secret(String base32Secret, int digits, long periodSeconds, HmacAlgorithm algorithm,
			int window) {
		return fromBase32Secret(base32Secret, digits, periodSeconds, algorithm, window, TotpClockTolerance.none());
	}

	public static Totp fromBase32Secret(String base32Secret, int digits, long periodSeconds, HmacAlgorithm algorithm,
			int window, TotpClockTolerance clockTolerance) {
		return new Totp(Base32.decode(base32Secret), digits, periodSeconds, algorithm, window, clockTolerance);
	}

	/**
	 * 按「步级 window + 秒级容差」合并后的验证范围。
	 */
	public String now() {
		return generateAt(clockMillis.getAsLong());
	}

	public String generateAt(long epochMillis) {
		return hotp.generate(timeStep(epochMillis));
	}

	public boolean verify(String code) {
		return verifyAt(code, clockMillis.getAsLong()) >= 0;
	}

	/**
	 * 在指定时刻验证；合并步级 {@code window} 与 {@link TotpClockTolerance}。
	 * @return 匹配到的时间步；未匹配返回 -1
	 */
	public long verifyAt(String code, long epochMillis) {
		long center = timeStep(epochMillis);
		long stepLo = Math.max(0, center - hotp.window());
		long stepHi = center + hotp.window();
		if (!clockTolerance.isZero()) {
			stepLo = Math.min(stepLo, timeStep(epochMillis - clockTolerance.backwardMillis()));
			stepHi = Math.max(stepHi, timeStep(epochMillis + clockTolerance.forwardMillis()));
		}
		if (stepLo > stepHi) {
			return -1L;
		}
		return hotp.verifyInStepRange(code, stepLo, stepHi);
	}

	public boolean matches(String code) {
		return verify(code);
	}

	public long timeStep(long epochMillis) {
		if (epochMillis < 0) {
			throw new IllegalArgumentException("epochMillis must be >= 0");
		}
		return epochMillis / periodMillis;
	}

	public long remainingMillis() {
		long now = clockMillis.getAsLong();
		return periodMillis - (now % periodMillis);
	}

	public int digits() {
		return hotp.digits();
	}

	public int window() {
		return hotp.window();
	}

	public TotpClockTolerance clockTolerance() {
		return clockTolerance;
	}

	public long periodSeconds() {
		return TimeUnit.MILLISECONDS.toSeconds(periodMillis);
	}

	public HmacAlgorithm algorithm() {
		return hotp.algorithm();
	}

	public String otpAuthUri(String issuer, String account, String base32Secret) {
		Objects.requireNonNull(issuer, "issuer");
		Objects.requireNonNull(account, "account");
		Objects.requireNonNull(base32Secret, "base32Secret");
		String label = urlEncode(issuer) + ":" + urlEncode(account);
		return "otpauth://totp/" + label + "?secret=" + base32Secret.replace(" ", "").toUpperCase() + "&issuer="
				+ urlEncode(issuer) + "&algorithm=" + algorithm().name() + "&digits=" + digits() + "&period="
				+ periodSeconds();
	}

	private static String urlEncode(String value) {
		StringBuilder sb = new StringBuilder();
		for (char c : value.toCharArray()) {
			if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '.'
					|| c == '_' || c == '~') {
				sb.append(c);
			}
			else {
				sb.append('%');
				sb.append(String.format("%02X", (int) c));
			}
		}
		return sb.toString();
	}

}