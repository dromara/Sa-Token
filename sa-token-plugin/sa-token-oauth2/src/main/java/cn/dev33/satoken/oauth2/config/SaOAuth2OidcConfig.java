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
package cn.dev33.satoken.oauth2.config;

import cn.dev33.satoken.json.SaJsonType;

import java.io.Serializable;

/**
 * Sa-Token OAuth2 Server 端 Oidc 配置类 Model
 *
 * @author click33
 * @since 1.39.0
 */
public class SaOAuth2OidcConfig implements SaJsonType, Serializable {

	private static final long serialVersionUID = -6541180061782004705L;

	/** iss 值，如不配置则自动计算 */
	public String iss;

	/** idToken 有效期（单位秒） 默认十分钟 */
	public long idTokenTimeout = 60 * 10;

	/**
	 * 是否开启 OIDC Discovery 与 JWKS 端点，默认关闭
	 */
	public boolean discoveryEnabled = false;

	/** idToken 签名算法，默认 HS256，可选 RS256 */
	public String idTokenSigningAlg = "HS256";

	/** RS256 签名私钥（PKCS#8 Base64 或 PEM） */
	public String rs256PrivateKey;

	/** RS256 验签公钥（X.509 Base64 或 PEM） */
	public String rs256PublicKey;

	/** RS256 公钥 ID，用于 JWKS 与 id_token 的 kid */
	public String rs256KeyId;


	/**
	 * 获取 iss 值，如不配置则自动计算
	 *
	 * @return /
	 */
	public String getIss() {
		return this.iss;
	}

	/**
	 * 设置 iss 值，如不配置则自动计算
	 *
	 * @param iss /
	 * @return 对象自身
	 */
	public SaOAuth2OidcConfig setIss(String iss) {
		this.iss = iss;
		return this;
	}

	/**
	 * 获取 idToken 有效期（单位秒） 默认十分钟
	 *
	 * @return /
	 */
	public long getIdTokenTimeout() {
		return this.idTokenTimeout;
	}

	/**
	 * 设置 idToken 有效期（单位秒） 默认十分钟
	 *
	 * @param idTokenTimeout /
	 * @return 对象自身
	 */
	public SaOAuth2OidcConfig setIdTokenTimeout(long idTokenTimeout) {
		this.idTokenTimeout = idTokenTimeout;
		return this;
	}

	/**
	 * 是否开启 OIDC Discovery 与 JWKS 端点
	 * @return /
	 */
	public boolean getDiscoveryEnabled() {
		return this.discoveryEnabled;
	}

	/**
	 * 设置是否开启 OIDC Discovery 与 JWKS 端点
	 * @param discoveryEnabled 是否开启
	 * @return 对象自身
	 */
	public SaOAuth2OidcConfig setDiscoveryEnabled(boolean discoveryEnabled) {
		this.discoveryEnabled = discoveryEnabled;
		return this;
	}

	/**
	 * 获取 idToken 签名算法
	 * @return /
	 */
	public String getIdTokenSigningAlg() {
		return this.idTokenSigningAlg;
	}

	/**
	 * 设置 idToken 签名算法
	 * @param idTokenSigningAlg 签名算法
	 * @return 对象自身
	 */
	public SaOAuth2OidcConfig setIdTokenSigningAlg(String idTokenSigningAlg) {
		this.idTokenSigningAlg = idTokenSigningAlg;
		return this;
	}

	/**
	 * 获取 RS256 签名私钥
	 * @return /
	 */
	public String getRs256PrivateKey() {
		return this.rs256PrivateKey;
	}

	/**
	 * 设置 RS256 签名私钥
	 * @param rs256PrivateKey 私钥
	 * @return 对象自身
	 */
	public SaOAuth2OidcConfig setRs256PrivateKey(String rs256PrivateKey) {
		this.rs256PrivateKey = rs256PrivateKey;
		return this;
	}

	/**
	 * 获取 RS256 验签公钥
	 * @return /
	 */
	public String getRs256PublicKey() {
		return this.rs256PublicKey;
	}

	/**
	 * 设置 RS256 验签公钥
	 * @param rs256PublicKey 公钥
	 * @return 对象自身
	 */
	public SaOAuth2OidcConfig setRs256PublicKey(String rs256PublicKey) {
		this.rs256PublicKey = rs256PublicKey;
		return this;
	}

	/**
	 * 获取 RS256 公钥 ID
	 * @return /
	 */
	public String getRs256KeyId() {
		return this.rs256KeyId;
	}

	/**
	 * 设置 RS256 公钥 ID
	 * @param rs256KeyId 公钥 ID
	 * @return 对象自身
	 */
	public SaOAuth2OidcConfig setRs256KeyId(String rs256KeyId) {
		this.rs256KeyId = rs256KeyId;
		return this;
	}

	@Override
	public String toString() {
		return "SaOAuth2OidcConfig{" +
				"iss='" + iss + '\'' +
				", idTokenTimeout=" + idTokenTimeout +
				", discoveryEnabled=" + discoveryEnabled +
				", idTokenSigningAlg='" + idTokenSigningAlg + '\'' +
				'}';
	}

}
