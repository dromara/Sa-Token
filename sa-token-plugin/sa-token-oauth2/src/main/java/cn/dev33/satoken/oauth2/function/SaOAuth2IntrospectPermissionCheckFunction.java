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
package cn.dev33.satoken.oauth2.function;

import java.util.function.BiFunction;

/**
 * 函数式接口：令牌内省权限检查
 *
 * <p>  参数：tokenClientId（令牌所属 clientId）, authClientId（当前认证 clientId）  </p>
 * <p>  返回：是否允许内省该令牌  </p>
 *
 * @author click33
 * @since 1.46.0
 */
@FunctionalInterface
public interface SaOAuth2IntrospectPermissionCheckFunction extends BiFunction<String, String, Boolean> {

}
