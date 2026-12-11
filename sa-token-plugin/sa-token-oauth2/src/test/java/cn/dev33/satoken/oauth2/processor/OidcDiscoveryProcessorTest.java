package cn.dev33.satoken.oauth2.processor;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.oauth2.SaOAuth2Manager;
import cn.dev33.satoken.oauth2.consts.SaOAuth2Consts;
import cn.dev33.satoken.oauth2.error.SaOAuth2ErrorCode;
import cn.dev33.satoken.oauth2.exception.SaOAuth2Exception;
import cn.dev33.satoken.oauth2.support.OAuth2Test;
import cn.dev33.satoken.oauth2.support.OAuth2TestSupport;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@OAuth2Test
public class OidcDiscoveryProcessorTest {

	private final OidcDiscoveryProcessor processor = new OidcDiscoveryProcessor();

	@BeforeEach
	public void reset() {
		OAuth2TestSupport.installDefaultConfig();
	}

	@Test
	public void dister_disabled_notHandle() {
		Object discovery = OAuth2TestSupport.withPath(SaOAuth2Consts.Api.openid_configuration,
				() -> processor.dister());
		Object jwks = OAuth2TestSupport.withPath(SaOAuth2Consts.Api.jwks,
				() -> processor.dister());
		Assertions.assertEquals(SaOAuth2Consts.NOT_HANDLE, discovery);
		Assertions.assertEquals(SaOAuth2Consts.NOT_HANDLE, jwks);
	}

	@Test
	public void discovery_post_30151() {
		SaOAuth2Manager.getServerConfig().getOidc().setDiscoveryEnabled(true);
		SaOAuth2Exception ex = Assertions.assertThrows(SaOAuth2Exception.class, () ->
				OAuth2TestSupport.withRequest(SaOAuth2Consts.Api.openid_configuration, "POST", null, null,
						() -> processor.dister()));
		Assertions.assertEquals(SaOAuth2ErrorCode.CODE_30151, ex.getCode());
	}

	@Test
	public void discovery_returnsStructureAndAbsoluteEndpoints() {
		SaOAuth2Manager.getServerConfig().getOidc().setDiscoveryEnabled(true);
		List<String> contentTypeHolder = new ArrayList<>();
		Map<String, Object> discoveryMap = OAuth2TestSupport.<Map<String, Object>>withPath(
				SaOAuth2Consts.Api.openid_configuration, () -> {
					@SuppressWarnings("unchecked")
					Map<String, Object> value = (Map<String, Object>) processor.dister();
					contentTypeHolder.add(((cn.dev33.satoken.context.mock.SaResponseForMock)
							SaHolder.getResponse()).headerMap.get("Content-Type"));
					return value;
				});
		Assertions.assertEquals("http://127.0.0.1", discoveryMap.get("issuer"));
		Assertions.assertEquals("http://127.0.0.1/oauth2/authorize", discoveryMap.get("authorization_endpoint"));
		Assertions.assertEquals("http://127.0.0.1/oauth2/token", discoveryMap.get("token_endpoint"));
		Assertions.assertEquals("http://127.0.0.1/oauth2/userinfo", discoveryMap.get("userinfo_endpoint"));
		Assertions.assertEquals("http://127.0.0.1/oauth2/jwks.json", discoveryMap.get("jwks_uri"));
		Assertions.assertEquals(Arrays.asList("code", "token"), discoveryMap.get("response_types_supported"));
		Assertions.assertEquals(Arrays.asList("public"), discoveryMap.get("subject_type_supported"));
		Assertions.assertEquals(Arrays.asList("HS256"), discoveryMap.get("id_token_signing_alg_values_supported"));
		Assertions.assertEquals(Arrays.asList("application/json; charset=utf-8"), contentTypeHolder);
	}

	@Test
	public void jwks_returnsEmptyKeys() {
		SaOAuth2Manager.getServerConfig().getOidc().setDiscoveryEnabled(true);
		List<String> contentTypeHolder = new ArrayList<>();
		@SuppressWarnings("unchecked")
		Map<String, Object> result = OAuth2TestSupport.<Map<String, Object>>withPath(
				SaOAuth2Consts.Api.jwks, () -> {
					@SuppressWarnings("unchecked")
					Map<String, Object> value = (Map<String, Object>) processor.dister();
					contentTypeHolder.add(((cn.dev33.satoken.context.mock.SaResponseForMock)
							SaHolder.getResponse()).headerMap.get("Content-Type"));
					return value;
				});
		Assertions.assertEquals(Arrays.asList(), result.get("keys"));
		Assertions.assertEquals(Arrays.asList("application/json; charset=utf-8"), contentTypeHolder);
	}

	@Test
	public void rs256_discoveryAndJwks_useConfiguredKey() throws Exception {
		SaOAuth2Manager.getServerConfig().getOidc().setDiscoveryEnabled(true);
		cn.dev33.satoken.oauth2.sign.OAuth2IdTokenSigner signer =
				cn.dev33.satoken.oauth2.sign.OAuth2IdTokenSigner.instance;
		java.util.HashMap<String, String> keys = cn.dev33.satoken.secure.SaSecureUtil.rsaGenerateKeyPair();
		SaOAuth2Manager.getServerConfig().getOidc()
				.setIdTokenSigningAlg(SaOAuth2Consts.IdTokenSigningAlg.RS256)
				.setRs256PrivateKey(keys.get("private"))
				.setRs256PublicKey(keys.get("public"))
				.setRs256KeyId("test-rs256");

		Map<String, Object> discoveryMap = OAuth2TestSupport.<Map<String, Object>>withPath(
				SaOAuth2Consts.Api.openid_configuration, () -> processor.buildDiscovery());
		Assertions.assertEquals(Arrays.asList("RS256"),
				discoveryMap.get("id_token_signing_alg_values_supported"));

		Map<String, Object> jwksMap = OAuth2TestSupport.<Map<String, Object>>withPath(
				SaOAuth2Consts.Api.jwks, () -> processor.jwks(SaHolder.getRequest()));
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> jwkList = (List<Map<String, Object>>) jwksMap.get("keys");
		Assertions.assertEquals(1, jwkList.size());
		Map<String, Object> jwk = jwkList.get(0);
		Assertions.assertEquals("RSA", jwk.get("kty"));
		Assertions.assertEquals("sig", jwk.get("use"));
		Assertions.assertEquals("RS256", jwk.get("alg"));
		Assertions.assertEquals("test-rs256", jwk.get("kid"));
		Assertions.assertNotNull(jwk.get("n"));
		Assertions.assertNotNull(jwk.get("e"));

		cn.hutool.jwt.JWT jwt = cn.hutool.jwt.JWT.of(signer.sign(
				new java.util.LinkedHashMap<String, Object>() {{
					put("iss", "http://iss");
					put("sub", "10001");
				}}));
		Assertions.assertEquals("RS256", jwt.getAlgorithm());
		Assertions.assertEquals("test-rs256", jwt.getHeader("kid"));
		Assertions.assertTrue(jwt.setSigner(cn.hutool.jwt.signers.JWTSignerUtil.rs256(signer.publicKey())).verify());
	}

}
