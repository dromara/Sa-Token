/*
 * Copyright 2020-2099 sa-token.com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package cn.dev33.satoken.oauth2.granttype.handler;

import cn.dev33.satoken.context.model.SaRequest;
import cn.dev33.satoken.oauth2.SaOAuth2Manager;
import cn.dev33.satoken.oauth2.consts.GrantType;
import cn.dev33.satoken.oauth2.consts.SaOAuth2Consts;
import cn.dev33.satoken.oauth2.consts.SaOAuth2Consts.CodeChallengeMethod;
import cn.dev33.satoken.oauth2.data.model.AccessTokenModel;
import cn.dev33.satoken.oauth2.data.model.CodeModel;
import cn.dev33.satoken.oauth2.data.model.request.ClientIdAndSecretModel;
import cn.dev33.satoken.oauth2.error.SaOAuth2ErrorCode;
import cn.dev33.satoken.oauth2.exception.SaOAuth2Exception;
import cn.dev33.satoken.util.SaFoxUtil;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Base64;
import java.security.MessageDigest;

/**
 * authorization_code grant_type 处理器
 *
 * @author click33
 * @since 1.39.0
 */
public class AuthorizationCodeGrantTypeHandler implements SaOAuth2GrantTypeHandlerInterface {

    @Override
    public String getHandlerGrantType() {
        return GrantType.authorization_code;
    }

    @Override
    public AccessTokenModel getAccessToken(SaRequest req, String clientId, List<String> scopes) {
        ClientIdAndSecretModel clientIdAndSecret = SaOAuth2Manager.getDataResolver().readClientIdAndSecret(req);
        String clientSecret = clientIdAndSecret.clientSecret;
        String code = req.getParamNotNull(SaOAuth2Consts.Param.code);
        String redirectUri = req.getParam(SaOAuth2Consts.Param.redirect_uri);

        // 校验参数
        CodeModel cm = SaOAuth2Manager.getTemplate().checkGainTokenParam(code, clientId, clientSecret, redirectUri);

        // PKCE 校验（RFC 7636）
        checkPkce(req, cm);

        // 构建 Access-Token、返回
        return SaOAuth2Manager.getDataGenerate().generateAccessToken(code);
    }

    /**
     * PKCE 校验：如果 Code 签发时携带了 code_challenge，则必须提供匹配的 code_verifier
     *
     * @param req 当前请求
     * @param cm 授权码 Model
     */
    protected void checkPkce(SaRequest req, CodeModel cm) {
        if(SaFoxUtil.isEmpty(cm.getCodeChallenge())) {
            return;
        }

        String codeVerifier = req.getParam(SaOAuth2Consts.Param.code_verifier);
        SaOAuth2Exception.throwBy(SaFoxUtil.isEmpty(codeVerifier),
                "请提供 code_verifier", SaOAuth2ErrorCode.CODE_30191);

        String method = cm.getCodeChallengeMethod();
        if(SaFoxUtil.isEmpty(method)) {
            method = CodeChallengeMethod.plain;
        }
        SaOAuth2Exception.throwBy(!CodeChallengeMethod.plain.equals(method) &&
                !CodeChallengeMethod.S256.equals(method),
                "不支持的 code_challenge_method: " + method, SaOAuth2ErrorCode.CODE_30191);

        String expectChallenge;
        if(CodeChallengeMethod.S256.equals(method)) {
            expectChallenge = s256(codeVerifier);
        } else {
            expectChallenge = codeVerifier;
        }

        SaOAuth2Exception.throwBy(!expectChallenge.equals(cm.getCodeChallenge()),
                "code_verifier 校验失败", SaOAuth2ErrorCode.CODE_30191);
    }

    /**
     * PKCE S256：BASE64URL-ENCODE(SHA256(ASCII(code_verifier)))
     */
    protected String s256(String codeVerifier) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(codeVerifier.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            throw new SaOAuth2Exception(e);
        }
    }

}
