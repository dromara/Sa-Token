package cn.dev33.satoken.oauth2.sign;

import cn.dev33.satoken.oauth2.SaOAuth2Manager;
import cn.dev33.satoken.oauth2.consts.SaOAuth2Consts;
import cn.dev33.satoken.oauth2.error.SaOAuth2ErrorCode;
import cn.dev33.satoken.oauth2.exception.SaOAuth2Exception;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * OIDC id_token 签名器
 *
 * @author Codex
 * @since 1.46.0
 */
public class OAuth2IdTokenSigner {

    public static OAuth2IdTokenSigner instance = new OAuth2IdTokenSigner();

    public String sign(Map<String, Object> claims) {
        String alg = getSigningAlg();
        if(isRs256(alg)) {
            cn.hutool.jwt.JWT jwt = cn.hutool.jwt.JWT.create().addPayloads(claims);
            String keyId = getKeyId();
            if(keyId != null) {
                jwt.getHeader().setKeyId(keyId);
            }
            return jwt.sign(cn.hutool.jwt.signers.JWTSignerUtil.rs256(privateKey()));
        }
        return cn.hutool.jwt.JWT.create().addPayloads(claims)
                .sign(cn.hutool.jwt.signers.JWTSignerUtil.hs256(sharedSecret().getBytes()));
    }

    public String getSigningAlg() {
        String alg = SaOAuth2Manager.getServerConfig().getOidc().getIdTokenSigningAlg();
        if(SaOAuth2Consts.IdTokenSigningAlg.HS256.equalsIgnoreCase(alg)) {
            return SaOAuth2Consts.IdTokenSigningAlg.HS256;
        }
        if(SaOAuth2Consts.IdTokenSigningAlg.RS256.equalsIgnoreCase(alg)) {
            return SaOAuth2Consts.IdTokenSigningAlg.RS256;
        }
        throw new SaOAuth2Exception("不支持的 OIDC id_token 签名算法：" + alg)
                .setCode(SaOAuth2ErrorCode.CODE_30173);
    }

    public String getKeyId() {
        return SaOAuth2Manager.getServerConfig().getOidc().getRs256KeyId();
    }

    public Map<String, Object> buildJwk() {
        if(!SaOAuth2Consts.IdTokenSigningAlg.RS256.equals(getSigningAlg())) {
            return null;
        }
        PublicKey publicKey = publicKey();
        RSAPublicKey rsaPublicKey = (RSAPublicKey) publicKey;
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        Map<String, Object> jwk = new LinkedHashMap<>();
        jwk.put("kty", SaOAuth2Consts.JwkKeyType.RSA);
        jwk.put("use", SaOAuth2Consts.JwkPublicKeyUse.SIG);
        jwk.put("alg", SaOAuth2Consts.JwkSigningAlg.RS256);
        String keyId = getKeyId();
        if(keyId != null) {
            jwk.put("kid", keyId);
        }
        jwk.put("n", encoder.encodeToString(rsaPublicKey.getModulus().toByteArray()));
        jwk.put("e", encoder.encodeToString(rsaPublicKey.getPublicExponent().toByteArray()));
        return jwk;
    }

    private String sharedSecret() {
        String secret = SaOAuth2Manager.getStpLogic().getConfigOrGlobal().getJwtSecretKey();
        SaOAuth2Exception.throwBy(isEmpty(secret), "请配置 jwt 秘钥", SaOAuth2ErrorCode.CODE_30171);
        return secret;
    }

    private PrivateKey privateKey() {
        String privateKey = SaOAuth2Manager.getServerConfig().getOidc().getRs256PrivateKey();
        SaOAuth2Exception.throwBy(isEmpty(privateKey), "RS256 id_token 需要配置 rs256-private-key",
                SaOAuth2ErrorCode.CODE_30171);
        return loadPrivateKey(privateKey);
    }

    public PublicKey publicKey() {
        String publicKey = SaOAuth2Manager.getServerConfig().getOidc().getRs256PublicKey();
        SaOAuth2Exception.throwBy(isEmpty(publicKey), "RS256 id_token 需要配置 rs256-public-key",
                SaOAuth2ErrorCode.CODE_30171);
        return loadPublicKey(publicKey);
    }

    private PrivateKey loadPrivateKey(String encodedKey) {
        try {
            byte[] encoded = Base64.getMimeDecoder().decode(removePemWrapper(encodedKey));
            return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(encoded));
        } catch(Exception e) {
            throw (SaOAuth2Exception) new SaOAuth2Exception("RS256 私钥解析失败：" + e.getMessage())
                    .setCode(SaOAuth2ErrorCode.CODE_30172).initCause(e);
        }
    }

    private PublicKey loadPublicKey(String encodedKey) {
        try {
            byte[] encoded = Base64.getMimeDecoder().decode(removePemWrapper(encodedKey));
            return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(encoded));
        } catch(Exception e) {
            throw (SaOAuth2Exception) new SaOAuth2Exception("RS256 公钥解析失败：" + e.getMessage())
                    .setCode(SaOAuth2ErrorCode.CODE_30172).initCause(e);
        }
    }

    private String removePemWrapper(String key) {
        return key.replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
    }

    private boolean isRs256(String alg) {
        return SaOAuth2Consts.IdTokenSigningAlg.RS256.equals(alg);
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().length() == 0;
    }

}
