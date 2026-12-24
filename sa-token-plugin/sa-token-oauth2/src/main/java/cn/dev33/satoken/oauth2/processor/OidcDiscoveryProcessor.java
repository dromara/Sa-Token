package cn.dev33.satoken.oauth2.processor;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.context.model.SaRequest;
import cn.dev33.satoken.context.model.SaResponse;
import cn.dev33.satoken.oauth2.SaOAuth2Manager;
import cn.dev33.satoken.oauth2.consts.GrantType;
import cn.dev33.satoken.oauth2.consts.SaOAuth2Consts;
import cn.dev33.satoken.oauth2.error.SaOAuth2ErrorCode;
import cn.dev33.satoken.oauth2.exception.SaOAuth2Exception;
import cn.dev33.satoken.oauth2.scope.CommonScope;
import cn.dev33.satoken.oauth2.scope.handler.OidcScopeHandler;
import cn.dev33.satoken.router.SaHttpMethod;
import cn.dev33.satoken.oauth2.sign.OAuth2IdTokenSigner;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * OIDC Discovery 与 JWKS 请求处理器
 *
 * @author Codex
 * @since 1.46.0
 */
public class OidcDiscoveryProcessor {

    public static OidcDiscoveryProcessor instance = new OidcDiscoveryProcessor();

    public Object dister() {
        SaRequest req = SaHolder.getRequest();
        if(!SaOAuth2Manager.getServerConfig().getOidc().getDiscoveryEnabled()) {
            return SaOAuth2Consts.NOT_HANDLE;
        }
        if(req.isPath(SaOAuth2Consts.Api.openid_configuration)) {
            return discovery(req);
        }
        if(req.isPath(SaOAuth2Consts.Api.jwks)) {
            return jwks(req);
        }
        return SaOAuth2Consts.NOT_HANDLE;
    }

    public Map<String, Object> discovery(SaRequest req) {
        checkMethod(req, SaHttpMethod.GET);
        SaResponse response = SaHolder.getResponse();
        response.setHeader("Content-Type", "application/json; charset=utf-8");
        return buildDiscovery();
    }

    public Map<String, Object> jwks(SaRequest req) {
        checkMethod(req, SaHttpMethod.GET);
        SaResponse response = SaHolder.getResponse();
        response.setHeader("Content-Type", "application/json; charset=utf-8");
        Map<String, Object> map = new LinkedHashMap<>();
        Object jwk = OAuth2IdTokenSigner.instance.buildJwk();
        map.put("keys", jwk == null ? Arrays.asList() : Arrays.asList(jwk));
        return map;
    }

    public Map<String, Object> buildDiscovery() {
        String issuer = new OidcScopeHandler().getIss();
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("issuer", issuer);
        map.put("authorization_endpoint", buildEndpoint(issuer, SaOAuth2Consts.Api.authorize));
        map.put("token_endpoint", buildEndpoint(issuer, SaOAuth2Consts.Api.token));
        map.put("userinfo_endpoint", buildEndpoint(issuer, "/oauth2/userinfo"));
        map.put("jwks_uri", buildEndpoint(issuer, SaOAuth2Consts.Api.jwks));
        map.put("response_types_supported", Arrays.asList(
                SaOAuth2Consts.ResponseType.code, SaOAuth2Consts.ResponseType.token));
        map.put("grant_types_supported", Arrays.asList(
                GrantType.authorization_code, GrantType.implicit, GrantType.refresh_token,
                GrantType.password, GrantType.client_credentials));
        map.put("subject_type_supported", Arrays.asList(SaOAuth2Consts.OidcDiscovery.subject_type));
        map.put("id_token_signing_alg_values_supported", Arrays.asList(
                OAuth2IdTokenSigner.instance.getSigningAlg()));
        map.put("scopes_supported", Arrays.asList(
				CommonScope.OPENID, CommonScope.UNIONID, CommonScope.USERID, CommonScope.OIDC));
        map.put("claims_supported", Arrays.asList("iss", "sub", "aud", "exp", "iat", "auth_time", "nonce", "acr", "amr", "azp"));
        return map;
    }

    public String buildEndpoint(String issuer, String path) {
        if(issuer.endsWith("/") && path.startsWith("/")) {
            return issuer + path.substring(1);
        }
        if(!issuer.endsWith("/") && !path.startsWith("/")) {
            return issuer + "/" + path;
        }
        return issuer + path;
    }

    private void checkMethod(SaRequest req, SaHttpMethod method) {
        SaOAuth2Exception.throwBy(!req.getMethod().equalsIgnoreCase(method.name()),
                "无效的请求 Method", SaOAuth2ErrorCode.CODE_30151);
    }

}
