package cn.dev33.satoken.oauth2.sign;

import cn.dev33.satoken.oauth2.SaOAuth2Manager;
import cn.dev33.satoken.oauth2.consts.SaOAuth2Consts;
import cn.dev33.satoken.oauth2.error.SaOAuth2ErrorCode;
import cn.dev33.satoken.oauth2.exception.SaOAuth2Exception;
import cn.dev33.satoken.oauth2.support.OAuth2Test;
import cn.dev33.satoken.oauth2.support.OAuth2TestSupport;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.signers.JWTSignerUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@OAuth2Test
public class OAuth2IdTokenSignerTest {

	private final OAuth2IdTokenSigner signer = OAuth2IdTokenSigner.instance;

	@BeforeEach
	public void reset() {
		OAuth2TestSupport.installDefaultConfig();
	}

	@Test
	public void defaultAlg_hs256AndSigns() {
		Assertions.assertEquals("HS256", signer.getSigningAlg());
		String token = signer.sign(claims());
		Assertions.assertEquals("HS256", JWT.of(token).getAlgorithm());
	}

	@Test
	public void rs256_signsAndVerifiesWithPublicKey() throws Exception {
		KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
		generator.initialize(2048);
		KeyPair keyPair = generator.generateKeyPair();
		Base64.Encoder encoder = Base64.getEncoder();
		SaOAuth2Manager.getServerConfig().getOidc()
				.setIdTokenSigningAlg(SaOAuth2Consts.IdTokenSigningAlg.RS256)
				.setRs256PrivateKey(encoder.encodeToString(keyPair.getPrivate().getEncoded()))
				.setRs256PublicKey(encoder.encodeToString(keyPair.getPublic().getEncoded()))
				.setRs256KeyId("kid-test");

		String token = signer.sign(claims());
		JWT jwt = JWT.of(token);
		Assertions.assertEquals("RS256", jwt.getAlgorithm());
		Assertions.assertEquals("kid-test", jwt.getHeader("kid"));
		Assertions.assertTrue(jwt.setSigner(JWTSignerUtil.rs256(signer.publicKey())).verify());
		Assertions.assertFalse(jwt.setSigner(JWTSignerUtil.hs256("wrong".getBytes())).verify());
	}

	@Test
	public void rs256_missingPrivateKey_30171() {
		SaOAuth2Manager.getServerConfig().getOidc()
				.setIdTokenSigningAlg(SaOAuth2Consts.IdTokenSigningAlg.RS256);
		SaOAuth2Exception ex = Assertions.assertThrows(SaOAuth2Exception.class,
				() -> signer.sign(claims()));
		Assertions.assertEquals(SaOAuth2ErrorCode.CODE_30171, ex.getCode());
	}

	@Test
	public void invalidAlg_30173() {
		SaOAuth2Manager.getServerConfig().getOidc().setIdTokenSigningAlg("HS999");
		SaOAuth2Exception ex = Assertions.assertThrows(SaOAuth2Exception.class,
				signer::getSigningAlg);
		Assertions.assertEquals(SaOAuth2ErrorCode.CODE_30173, ex.getCode());
	}

	private Map<String, Object> claims() {
		Map<String, Object> claims = new LinkedHashMap<>();
		claims.put("iss", "http://iss");
		claims.put("sub", "10001");
		return claims;
	}

}
