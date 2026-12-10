package com.lind.algorithm.jwt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.KeyFactory;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.Security;
import java.security.spec.ECGenParameterSpec;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.junit.jupiter.api.Test;

/**
 * JWT ES256 依赖 EC 密钥；JCA 里 {@link KeyFactory} 的标准算法名是 {@code EC}，不是 {@code ECDSA}。
 * Keycloak 旧版 {@code JWKParser} 若使用 {@code ECDSA}，在默认 SunJCE 下会抛出与本测试相同的异常。
 */
class SignTest {

	@Test
	void sunEcProviderUsesEcNotEcdsaAsKeyFactoryName() throws Exception {
		assertEquals("EC", KeyFactory.getInstance("EC", "SunEC").getAlgorithm());

		// Keycloak 旧 JWKParser 使用 "ECDSA"；SunEC 只认 "EC"，故未注册 BC 时会报 KeyFactory not
		// available
		assertThrows(NoSuchAlgorithmException.class, () -> KeyFactory.getInstance("ECDSA", "SunEC"));

		KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC", "SunEC");
		kpg.initialize(new ECGenParameterSpec("secp256r1"));
		assertEquals("EC", kpg.generateKeyPair().getPublic().getAlgorithm());
	}

	@Test
	void bouncyCastleAcceptsEcdsaKeyFactoryAlias() throws Exception {
		if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
			Security.addProvider(new BouncyCastleProvider());
		}
		KeyFactory kf = KeyFactory.getInstance("ECDSA", BouncyCastleProvider.PROVIDER_NAME);
		assertEquals("ECDSA", kf.getAlgorithm());
	}

}