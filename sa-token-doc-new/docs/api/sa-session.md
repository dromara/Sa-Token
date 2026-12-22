---
title: "Sa-Token SaSession-会话对象"
keywords: "Sa-Token,sa-token,satoken,Sa-Token文档,SaSession-会话对象,API手册"
description: "SaSession 会话对象 API：覆盖 Account-Session 与 Token-Session 的 id、创建时间、loginType、loginId 读写；SaTerminalInfo 终端列表增删、按设备类型筛选与信任设备判断；以及 get/set 类型转换、dataMap、超时续期与注销等缓存用法。"
---

# SaSession-会话对象

SaSession-会话对象，专业数据缓存组件。

--- 

### 1、常量 
``` java
SaSession.USER= "USER";   // 在 Session 上存储用户对象时建议使用的key 
SaSession.ROLE_LIST = "ROLE_LIST";   // 在 Session 上存储角色时建议使用的key 
SaSession.PERMISSION_LIST = "PERMISSION_LIST";   // 在 Session 上存储权限时建议使用的key 
```


### 2、构建相关 
``` java
session.getId();   // 获取此 Session 的 id 
session.setId(id);   // 写入此 Session 的 id
session.getCreateTime();   // 返回当前会话创建时间（时间戳）
session.setCreateTime(createTime);   // 写入此 Session 的创建时间（时间戳）
session.getType();   // 获取此 Session 的类型
session.setType(type);   // 写入此 Session 的类型
session.getLoginType();   // 获取此 Session 的账号类型
session.setLoginType(loginType);   // 写入此 Session 的账号类型
session.getLoginId();   // 获取此 Session 的账号 id
session.setLoginId(loginId);   // 写入此 Session 的账号 id
session.getToken();   // 获取此 Session 的 token 值
session.setToken(token);   // 写入此 Session 的 token 值
```


### 3、SaTerminalInfo 相关 
``` java
session.setTerminalList(terminalList);   // 写入登录终端信息列表
session.getTerminalList();   // 获取登录终端信息列表
session.terminalListCopy();   // 获取 登录终端信息列表 (拷贝副本)
session.getTerminalListByDeviceType(deviceType);   // 获取 登录终端信息列表 (拷贝副本)，根据 deviceType 筛选
session.getTokenValueListByDeviceType(deviceType);   // 获取指定设备类型的 token 值列表
session.getTerminal(tokenValue);   // 查找一个终端信息，根据 tokenValue
session.addTerminal(terminal);   // 添加一个终端信息
session.removeTerminal(tokenValue);   // 移除一个终端信息
session.forEachTerminalList((session, terminal) -> {});   // 遍历登录终端信息列表
session.getHistoryTerminalCount();   // 获取历史终端数量
session.setHistoryTerminalCount(count);   // 设置历史终端数量
session.isTrustDeviceId("xxxxxxxxxxxxxxxxxxxxxxxx");   // 判断指定设备 id 是否为可信任设备
```


### 4、一些操作
``` java
session.update();   // 更新Session（从持久库更新刷新一下）
session.logout();   // 注销Session (从持久库删除)
session.logoutByTerminalCountToZero();   // 当 Session 上的 SaTerminalInfo 数量为零时，注销会话 
session.timeout();   // 获取此Session的剩余存活时间 (单位: 秒)
session.updateTimeout(timeout);   // 修改此Session的剩余存活时间
session.updateMinTimeout(minTimeout);   // 修改此Session的最小剩余存活时间 (只有在 Session 的过期时间低于指定的 minTimeout 时才会进行修改)
session.updateMaxTimeout(maxTimeout);   // 修改此Session的最大剩余存活时间 (只有在 Session 的过期时间高于指定的 maxTimeout 时才会进行修改)
```


### 5、存取值 
``` java
session.get(key);   // 取值
session.get(key, defaultValue);   // 取值 (指定默认值)
session.get(key, () -> {});   // 取值 (如果值为 null，则执行 fun 函数获取值，并把函数返回值写入缓存) 
session.getString(key);   // 取值 (转String类型)
session.getInt(key);   // 取值 (转int类型)
session.getLong(key);   // 取值 (转long类型)
session.getDouble(key);   // 取值 (转double类型)
session.getFloat(key);   // 取值 (转float类型)
session.getModel(key, clazz);   // 取值 (指定转换类型)
session.getModel(key, clazz, defaultValue);   // 取值 (指定转换类型, 并指定值为Null时返回的默认值)
session.getList(key, elementClass);   // 取值 (指定 List 元素类型，值为 null 时返回空 List)
session.getSet(key, elementClass);   // 取值 (指定 Set 元素类型，值为 null 时返回空 Set)
session.getMap(key, keyClass, valueClass);   // 取值 (指定 Map 键值类型，值为 null 时返回空 Map)
session.getList(key, elementClass, () -> {});   // 取值 (指定 List 元素类型；值为 null 时执行 fun 获取值并写入)
session.getSet(key, elementClass, () -> {});   // 取值 (指定 Set 元素类型；值为 null 时执行 fun 获取值并写入)
session.getMap(key, keyClass, valueClass, () -> {});   // 取值 (指定 Map 键值类型；值为 null 时执行 fun 获取值并写入)
session.has(key);   // 是否含有某个key
session.set(key, value);   // 写值
session.setByNull(key, value);   // 写值 (只有在此 key 原本无值的情况下才会写入)
session.delete(key);   // 删值 
session.keys();   // 返回当前Session的所有key 
session.clear();   // 清空所有值 
session.getDataMap();   // 获取数据挂载集合（如果更新map里的值，请调用session.update()方法避免产生脏数据 ） 
session.setDataMap(dataMap);   // 写入数据挂载集合
session.refreshDataMap(dataMap);   // 写入数据集合 (不改变底层对象，只将此dataMap所有数据进行替换) 
```







