package cn.dev33.satoken.oauth2.granttype.handler;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.oauth2.SaOAuth2Manager;
import cn.dev33.satoken.oauth2.consts.GrantType;
import cn.dev33.satoken.oauth2.consts.SaOAuth2Consts;
import cn.dev33.satoken.oauth2.data.model.AccessTokenModel;
import cn.dev33.satoken.oauth2.data.model.CodeModel;
import cn.dev33.satoken.oauth2.error.SaOAuth2ErrorCode;
import cn.dev33.satoken.oauth2.exception.SaOAuth2Exception;
import cn.dev33.satoken.oauth2.support.OAuth2Test;
import cn.dev33.satoken.oauth2.support.OAuth2TestSupport;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

@OAuth2Test
public class AuthorizationCodeGrantTypeHandlerTest {

	private static final String CODE_VERIFIER = "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk";
	private static final String CODE_CHALLENGE_S256 = "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM";

	private final AuthorizationCodeGrantTypeHandler handler = new AuthorizationCodeGrantTypeHandler();

	@BeforeEach
	public void reset() {
		OAuth2TestSupport.installDefaultConfig();
	}

	@Test
	public void getHandlerGrantType() {
		Assertions.assertEquals(GrantType.authorization_code, handler.getHandlerGrantType());
	}

	@Test
	public void getAccessToken_noChallengeBackwardCompatibility() {
		CodeModel cm = generateCode(null, null);
		AccessTokenModel at = exchangeCode(cm, null);
		Assertions.assertEquals(OAuth2TestSupport.CLIENT_ID, at.clientId);
	}

	@Test
	public void getAccessToken_plainChallengeSuccess() {
		CodeModel cm = generateCode(CODE_VERIFIER, null);
		AccessTokenModel at = exchangeCode(cm, CODE_VERIFIER);
		Assertions.assertEquals(OAuth2TestSupport.LOGIN_ID, at.loginId);
	}

	@Test
	public void getAccessToken_plainChallengeFailure() {
		CodeModel cm = generateCode("invalid-challenge", null);
		SaOAuth2Exception ex = Assertions.assertThrows(SaOAuth2Exception.class, () ->
				exchangeCode(cm, CODE_VERIFIER));
		Assertions.assertEquals(SaOAuth2ErrorCode.CODE_30191, ex.getCode());
	}

	@Test
	public void getAccessToken_s256ChallengeSuccess() {
		CodeModel cm = generateCode(CODE_CHALLENGE_S256, SaOAuth2Consts.CodeChallengeMethod.S256);
		AccessTokenModel at = exchangeCode(cm, CODE_VERIFIER);
		Assertions.assertEquals(OAuth2TestSupport.LOGIN_ID, at.loginId);
	}

	@Test
	public void getAccessToken_s256ChallengeFailure() {
		CodeModel cm = generateCode(CODE_CHALLENGE_S256, SaOAuth2Consts.CodeChallengeMethod.S256);
		SaOAuth2Exception ex = Assertions.assertThrows(SaOAuth2Exception.class, () ->
				exchangeCode(cm, "invalid-verifier"));
		Assertions.assertEquals(SaOAuth2ErrorCode.CODE_30191, ex.getCode());
	}

	@Test
	public void getAccessToken_missingVerifier() {
		CodeModel cm = generateCode(CODE_CHALLENGE_S256, SaOAuth2Consts.CodeChallengeMethod.S256);
		SaOAuth2Exception ex = Assertions.assertThrows(SaOAuth2Exception.class, () ->
				exchangeCode(cm, null));
		Assertions.assertEquals(SaOAuth2ErrorCode.CODE_30191, ex.getCode());
	}

	private CodeModel generateCode(String codeChallenge, String codeChallengeMethod) {
		CodeModel cm = new CodeModel("code-" + System.nanoTime(), OAuth2TestSupport.CLIENT_ID,
				Collections.singletonList("openid"), OAuth2TestSupport.LOGIN_ID,
				OAuth2TestSupport.REDIRECT, null)
				.setCodeChallenge(codeChallenge)
				.setCodeChallengeMethod(codeChallengeMethod);
		SaOAuth2Manager.getDao().saveCode(cm);
		return cm;
	}

	private AccessTokenModel exchangeCode(CodeModel cm, String codeVerifier) {
		return OAuth2TestSupport.withPost("/oauth2/token", OAuth2TestSupport.params(
						"code", cm.code,
						"client_id", OAuth2TestSupport.CLIENT_ID,
						"client_secret", OAuth2TestSupport.CLIENT_SECRET,
						"redirect_uri", OAuth2TestSupport.REDIRECT,
						SaOAuth2Consts.Param.code_verifier, codeVerifier),
				() -> handler.getAccessToken(SaHolder.getRequest(), OAuth2TestSupport.CLIENT_ID,
						Collections.singletonList("openid")));
	}

}
