
---

### 2.5 健康预警模块 - HealthAlertController
**基础路径**: `/api/health-alert`

> 所有接口均为【需登录】

---

#### 2.5.1 获取预警详情
- **接口URL**: `GET /api/health-alert/detail/{alertId}`
- **接口用途**: 获取单条健康预警的详细信息
- **鉴权要求**: 【需登录】

路径参数: alertId(Long,必填)

**响应数据：**

data字段详情（HealthAlertVO）:

| 字段名 | 类型 | 描述 |
|--------|------|------|
| alertId | Long | 预警ID |
| elderId | Long | 老人ID |
| elderName | String | 老人姓名 |
| alertType | String | 预警类型编码 |
| alertTypeDesc | String | 预警类型描述 |
| alertLevel | String | 预警级别（INFO/WARNING/DANGER） |
| alertLevelDesc | String | 预警级别描述 |
| message | String | 预警消息内容 |
| handled | Integer | 处理状态（0未处理 1已处理） |
| handledDesc | String | 处理状态描述 |
| createdAt | LocalDateTime | 创建时间 |

---

#### 2.5.2 预警分页查询
- **接口URL**: `GET /api/health-alert/page`
- **接口用途**: 分页查询健康预警列表
- **鉴权要求**: 【需登录】

**请求参数：**

URL查询参数（HealthAlertQueryDTO）:

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| pageNum | Integer | 否（默认1） | 页码 |
| pageSize | Integer | 否（默认10） | 每页条数 |
| elderId | Long | 否 | 老人ID |
| alertLevel | String | 否 | 预警级别（INFO/WARNING/DANGER） |
| handled | Integer | 否 | 处理状态（0未处理 1已处理） |
| startTime | LocalDateTime | 否 | 开始时间 |
| endTime | LocalDateTime | 否 | 结束时间 |

**响应数据：** data字段: PageResult&lt;HealthAlertVO&gt;

---

#### 2.5.3 获取所有未处理预警
- **接口URL**: `GET /api/health-alert/unhandled`
- **接口用途**: 获取当前所有未处理的健康预警
- **鉴权要求**: 【需登录】

**请求参数：** 无

**响应数据：** data字段: List&lt;HealthAlertVO&gt;

---

#### 2.5.4 标记预警为已处理
- **接口URL**: `PUT /api/health-alert/handle/{alertId}`
- **接口用途**: 将预警标记为已处理
- **鉴权要求**: 【需登录】

路径参数: alertId(Long,必填)

**响应数据：** data字段: Boolean（true=操作成功）

---

#### 2.5.5 忽略预警
- **接口URL**: `PUT /api/health-alert/ignore/{alertId}`
- **接口用途**: 忽略指定的健康预警
- **鉴权要求**: 【需登录】

路径参数: alertId(Long,必填)

**响应数据：** data字段: Boolean（true=操作成功）

---

#### 2.5.6 转诊
- **接口URL**: `PUT /api/health-alert/referral/{alertId}`
- **接口用途**: 对预警对应的老人进行转诊处理
- **鉴权要求**: 【需登录】

**请求参数：**

路径参数:

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| alertId | Long | 是 | 预警ID |

URL查询参数:

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| message | String | 是 | 转诊说明 |

**响应数据：** data字段: Boolean（true=操作成功）

---

#### 2.5.7 预警统计
- **接口URL**: `GET /api/health-alert/statistics`
- **接口用途**: 获取指定时间段内的预警统计数据
- **鉴权要求**: 【需登录】

**请求参数：**

URL查询参数:

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| startTime | LocalDateTime | 是（@DateTimeFormat） | 统计开始时间，格式"yyyy-MM-dd'T'HH:mm:ss" |
| endTime | LocalDateTime | 是（@DateTimeFormat） | 统计结束时间，格式"yyyy-MM-dd'T'HH:mm:ss" |

**响应数据：**

data字段详情（AlertStatisticsVO）:

| 字段名 | 类型 | 描述 |
|--------|------|------|
| totalCount | Integer | 总预警数 |
| unhandledCount | Integer | 未处理数 |
| handledCount | Integer | 已处理数 |
| levelStatistics | Map&lt;String, Integer&gt; | 按级别统计（INFO/WARNING/DANGER → 数量） |
| elderStatistics | Map&lt;Long, Integer&gt; | 按老人ID统计（老人ID → 预警数量） |

---

### 2.6 健康评估模块 - HealthAssessmentController
**基础路径**: `/api/assessment`

> 所有接口均为【需登录】

---

#### 2.6.1 新增健康评估
- **接口URL**: `POST /api/assessment/add`
- **接口用途**: 创建一条新的健康评估记录
- **鉴权要求**: 【需登录】

**请求参数：**

Body JSON参数（HealthAssessmentDTO）:

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| assessmentId | Long | 否 | 评估ID（新增不传） |
| elderId | Long | 是（@NotNull） | 老人ID |
| doctorId | Long | 是（@NotNull） | 医生ID |
| assessmentType | String | 是（@NotBlank） | 评估类型（ADL/MMSE/FALL_RISK/NUTRITION/DEPRESSION/PRESSURE_SORE/PAIN） |
| rawScore | Integer | 是（@NotNull） | 原始得分 |
| maxScore | Integer | 是（@NotNull） | 量表最高分 |

**响应数据：** data字段: Long（新增评估ID）

---

#### 2.6.2 更新健康评估
- **接口URL**: `PUT /api/assessment/update`
- **接口用途**: 更新已有的健康评估记录
- **鉴权要求**: 【需登录】

**请求参数：** Body JSON参数（HealthAssessmentDTO，同2.6.1，assessmentId必填）

**响应数据：** data字段: Boolean（true=更新成功）

---

#### 2.6.3 获取评估详情
- **接口URL**: `GET /api/assessment/detail/{assessmentId}`
- **接口用途**: 获取单条健康评估的详细信息
- **鉴权要求**: 【需登录】

路径参数: assessmentId(Long,必填)

**响应数据：**

data字段详情（HealthAssessmentVO）:

| 字段名 | 类型 | 描述 |
|--------|------|------|
| assessmentId | Long | 评估ID |
| elderId | Long | 老人ID |
| elderName | String | 老人姓名 |
| doctorId | Long | 医生ID |
| doctorName | String | 医生姓名 |
| assessmentType | String | 评估类型编码 |
| assessmentTypeDesc | String | 评估类型描述 |
| rawScore | Integer | 原始得分 |
| riskScore | Integer | 风险评分（0-100标准化） |
| riskLevel | String | 风险等级 |
| riskLevelDesc | String | 风险等级描述 |
| result | String | 评估结论 |
| advice | String | 建议措施 |
| createdAt | LocalDateTime | 评估时间 |

---

#### 2.6.4 评估分页查询
- **接口URL**: `GET /api/assessment/page`
- **接口用途**: 分页查询健康评估列表
- **鉴权要求**: 【需登录】

**请求参数：**

URL查询参数（AssessmentQueryDTO）:

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| pageNum | Integer | 否（默认1） | 页码 |
| pageSize | Integer | 否（默认10） | 每页条数 |
| elderId | Long | 否 | 老人ID |
| doctorId | Long | 否 | 医生ID |
| assessmentType | String | 否 | 评估类型 |
| riskLevel | String | 否 | 风险等级 |
| startTime | LocalDateTime | 否 | 开始时间 |
| endTime | LocalDateTime | 否 | 结束时间 |

**响应数据：** data字段: PageResult&lt;HealthAssessmentVO&gt;

---

#### 2.6.5 评估时间线
- **接口URL**: `GET /api/assessment/timeline/{elderId}`
- **接口用途**: 获取指定老人所有评估记录（按时间倒序）
- **鉴权要求**: 【需登录】

路径参数: elderId(Long,必填)

**响应数据：** data字段: List&lt;HealthAssessmentVO&gt;

---

#### 2.6.6 按类型查询评估列表
- **接口URL**: `GET /api/assessment/list/{elderId}`
- **接口用途**: 获取指定老人特定类型的评估记录
- **鉴权要求**: 【需登录】

路径参数: elderId(Long,必填)

URL查询参数: assessmentType(String,可选 ADL/MMSE等)

**响应数据：** data字段: List&lt;HealthAssessmentVO&gt;

---

#### 2.6.7 删除评估记录
- **接口URL**: `DELETE /api/assessment/delete/{assessmentId}`
- **接口用途**: 删除指定的健康评估记录
- **鉴权要求**: 【需登录】

路径参数: assessmentId(Long,必填)

**响应数据：** data字段: Boolean（true=删除成功）

---

#### 2.6.8 评估统计
- **接口URL**: `GET /api/assessment/statistics`
- **接口用途**: 获取评估相关统计数据
- **鉴权要求**: 【需登录】

**请求参数：**

URL查询参数:

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| elderId | Long | 否 | 老人ID |
| doctorId | Long | 否 | 医生ID |

**响应数据：**

data字段详情（AssessmentStatisticsVO）:

| 字段名 | 类型 | 描述 |
|--------|------|------|
| totalCount | Integer | 总评估数 |
| riskLevelStatistics | Map&lt;String, Integer&gt; | 按风险等级统计 |
| typeStatistics | Map&lt;String, Integer&gt; | 按评估类型统计 |

---

#### 2.6.9 导出评估列表Excel
- **接口URL**: `GET /api/assessment/export`
- **接口用途**: 按条件导出健康评估列表为Excel文件
- **鉴权要求**: 【需登录】
- **特殊标记**: 【Excel导出】

**请求参数：** URL查询参数（AssessmentQueryDTO，同2.6.4）

**响应数据：**

直接返回Excel文件流，响应头：
- `Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`
- `Content-Disposition: attachment; filename=xxx.xlsx`

> 前端需使用Blob方式接收并触发下载

---

### 2.7 干预记录模块 - InterventionController
**基础路径**: `/api/intervention`

> 所有接口均为【需登录】

---

#### 2.7.1 新增干预记录
- **接口URL**: `POST /api/intervention/add`
- **接口用途**: 创建一条新的干预记录
- **鉴权要求**: 【需登录】

**请求参数：**

Body JSON参数（InterventionRecordDTO）:

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| interventionId | Long | 否 | 干预ID（新增不传） |
| recordId | Long | 是（@NotNull） | 关联随访记录ID |
| elderId | Long | 是（@NotNull） | 老人ID |
| doctorId | Long | 是（@NotNull） | 医生ID |
| interventionType | String | 是（@NotBlank） | 干预类型（MEDICATION/DIET/PSYCHOLOGICAL/REHABILITATION/REFERRAL） |
| description | String | 是（@NotBlank） | 干预描述 |
| effect | String | 否 | 干预效果 |

**响应数据：** data字段: Long（新增干预记录ID）

---

#### 2.7.2 更新干预记录
- **接口URL**: `PUT /api/intervention/update`
- **接口用途**: 更新已有的干预记录
- **鉴权要求**: 【需登录】

**请求参数：** Body JSON参数（InterventionRecordDTO，同2.7.1，interventionId必填）

**响应数据：** data字段: Boolean（true=更新成功）

---

#### 2.7.3 获取干预记录详情
- **接口URL**: `GET /api/intervention/detail/{interventionId}`
- **接口用途**: 获取单条干预记录详情
- **鉴权要求**: 【需登录】

路径参数: interventionId(Long,必填)

**响应数据：**

data字段详情（InterventionRecordVO）:

| 字段名 | 类型 | 描述 |
|--------|------|------|
| interventionId | Long | 干预记录ID |
| recordId | Long | 关联随访记录ID |
| followupContent | String | 关联的随访内容 |
| elderId | Long | 老人ID |
| elderName | String | 老人姓名 |
| doctorId | Long | 医生ID |
| doctorName | String | 医生姓名 |
| interventionType | String | 干预类型编码 |
| interventionTypeDesc | String | 干预类型描述 |
| description | String | 干预描述 |
| effect | String | 干预效果 |
| createdAt | LocalDateTime | 创建时间 |

---

#### 2.7.4 干预记录分页查询
- **接口URL**: `GET /api/intervention/page`
- **接口用途**: 分页查询干预记录列表
- **鉴权要求**: 【需登录】

**请求参数：**

URL查询参数（InterventionQueryDTO）:

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| pageNum | Integer | 否（默认1） | 页码 |
| pageSize | Integer | 否（默认10） | 每页条数 |
| elderId | Long | 否 | 老人ID |
| doctorId | Long | 否 | 医生ID |
| recordId | Long | 否 | 随访记录ID |
| interventionType | String | 否 | 干预类型 |
| startTime | LocalDateTime | 否 | 开始时间 |
| endTime | LocalDateTime | 否 | 结束时间 |

**响应数据：** data字段: PageResult&lt;InterventionRecordVO&gt;

---

#### 2.7.5 按老人ID查询干预记录
- **接口URL**: `GET /api/intervention/list/elder/{elderId}`
- **接口用途**: 获取指定老人的所有干预记录
- **鉴权要求**: 【需登录】

路径参数: elderId(Long,必填)

**响应数据：** data字段: List&lt;InterventionRecordVO&gt;

---

#### 2.7.6 按随访记录ID查询干预记录
- **接口URL**: `GET /api/intervention/list/record/{recordId}`
- **接口用途**: 获取指定随访记录关联的所有干预记录
- **鉴权要求**: 【需登录】

路径参数: recordId(Long,必填)

**响应数据：** data字段: List&lt;InterventionRecordVO&gt;

---

#### 2.7.7 删除干预记录
- **接口URL**: `DELETE /api/intervention/delete/{interventionId}`
- **接口用途**: 删除指定的干预记录
- **鉴权要求**: 【需登录】

路径参数: interventionId(Long,必填)

**响应数据：** data字段: Boolean（true=删除成功）

---

#### 2.7.8 干预统计
- **接口URL**: `GET /api/intervention/statistics`
- **接口用途**: 获取干预相关统计数据
- **鉴权要求**: 【需登录】

**请求参数：**

URL查询参数:

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| elderId | Long | 否 | 老人ID |
| doctorId | Long | 否 | 医生ID |

**响应数据：**

data字段详情（InterventionStatisticsVO）:

| 字段名 | 类型 | 描述 |
|--------|------|------|
| totalCount | Integer | 总干预记录数 |
| typeStatistics | Map&lt;String, Integer&gt; | 按干预类型统计 |

---

### 2.8 账户管理模块 - AccountController
**基础路径**: `/api/account`

> 所有接口均为【需登录】

---

#### 2.8.1 获取账户信息
- **接口URL**: `GET /api/account/detail/{accountId}`
- **接口用途**: 根据账户ID获取账户详细信息
- **鉴权要求**: 【需登录】

路径参数: accountId(Long,必填)

**响应数据：**

data字段详情（AccountVO）:

| 字段名 | 类型 | 描述 |
|--------|------|------|
| accountId | Long | 账户ID |
| userId | Long | 关联用户ID |
| username | String | 用户名 |
| balance | BigDecimal | 当前余额 |
| type | String | 账户类型编码 |
| typeDesc | String | 账户类型描述 |
| status | Integer | 账户状态 |
| statusDesc | String | 状态描述 |
| createdAt | LocalDateTime | 创建时间 |

---

#### 2.8.2 按用户ID查账户
- **接口URL**: `GET /api/account/user/{userId}`
- **接口用途**: 根据用户ID查询其关联账户
- **鉴权要求**: 【需登录】

路径参数: userId(Long,必填)

**响应数据：** data字段: AccountVO（结构同2.8.1）

---

#### 2.8.3 查询账户余额
- **接口URL**: `GET /api/account/balance/{accountId}`
- **接口用途**: 查询指定账户的当前余额
- **鉴权要求**: 【需登录】

路径参数: accountId(Long,必填)

**响应数据：** data字段: BigDecimal（当前余额）

---

#### 2.8.4 账户充值
- **接口URL**: `POST /api/account/recharge`
- **接口用途**: 向账户充值
- **鉴权要求**: 【需登录】

**请求参数：**

Body JSON参数（AccountTransactionDTO）:

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| accountId | Long | 是（@NotNull） | 账户ID |
| amount | BigDecimal | 是（@NotNull, @DecimalMin("0.01")） | 充值金额 |
| txType | String | 是（@NotNull） | 交易类型，固定传"RECHARGE" |
| description | String | 否 | 交易描述 |

**响应数据：** data字段: Long（交易流水ID）

---

#### 2.8.5 账户消费
- **接口URL**: `POST /api/account/consume`
- **接口用途**: 账户消费扣款
- **鉴权要求**: 【需登录】

**请求参数：** Body JSON参数（AccountTransactionDTO，同2.8.4，txType传"CONSUME"）

**响应数据：** data字段: Long（交易流水ID）

---

#### 2.8.6 账户退款
- **接口URL**: `POST /api/account/refund`
- **接口用途**: 账户退款
- **鉴权要求**: 【需登录】

**请求参数：** Body JSON参数（AccountTransactionDTO，同2.8.4，txType传"REFUND"）

**响应数据：** data字段: Long（交易流水ID）

---

#### 2.8.7 交易流水分页查询
- **接口URL**: `GET /api/account/transaction/page`
- **接口用途**: 分页查询账户交易流水
- **鉴权要求**: 【需登录】

**请求参数：**

URL查询参数（TransactionQueryDTO）:

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| pageNum | Integer | 否（默认1） | 页码 |
| pageSize | Integer | 否（默认10） | 每页条数 |
| accountId | Long | 否 | 账户ID |
| txType | String | 否 | 交易类型（RECHARGE/CONSUME/REFUND） |
| startTime | LocalDateTime | 否 | 开始时间 |
| endTime | LocalDateTime | 否 | 结束时间 |

**响应数据：**

data字段: PageResult&lt;AccountTransactionVO&gt;

AccountTransactionVO:

| 字段名 | 类型 | 描述 |
|--------|------|------|
| txId | Long | 流水ID |
| accountId | Long | 账户ID |
| amount | BigDecimal | 交易金额 |
| txType | String | 交易类型编码 |
| txTypeDesc | String | 交易类型描述 |
| description | String | 交易描述 |
| createdAt | LocalDateTime | 交易时间 |

---

#### 2.8.8 账户统计
- **接口URL**: `GET /api/account/statistics/{accountId}`
- **接口用途**: 获取指定账户的统计信息
- **鉴权要求**: 【需登录】

路径参数: accountId(Long,必填)

**响应数据：**

data字段详情（AccountStatisticsVO）:

| 字段名 | 类型 | 描述 |
|--------|------|------|
| balance | BigDecimal | 当前余额 |
| totalRecharge | BigDecimal | 累计充值 |
| totalConsume | BigDecimal | 累计消费 |
| totalRefund | BigDecimal | 累计退款 |
| typeStatistics | Map&lt;String, BigDecimal&gt; | 按交易类型统计金额 |

---

#### 2.8.9 老人服务汇总
- **接口URL**: `GET /api/account/elder/service-summary/{elderId}`
- **接口用途**: 获取指定老人的综合服务汇总信息
- **鉴权要求**: 【需登录】

路径参数: elderId(Long,必填)

**响应数据：**

data字段详情（ElderServiceSummaryVO）:

| 字段名 | 类型 | 描述 |
|--------|------|------|
| elderId | Long | 老人ID |
| elderName | String | 老人姓名 |
| doctorId | Long | 负责医生ID |
| doctorName | String | 负责医生姓名 |
| serviceStatus | String | 服务状态编码 |
| serviceStatusDesc | String | 服务状态描述 |
| followupPlanCount | Integer | 随访计划数 |
| followupRecordCount | Integer | 随访记录数 |
| assessmentCount | Integer | 评估次数 |
| alertCount | Integer | 预警次数 |
| interventionCount | Integer | 干预次数 |

---

#### 2.8.10 分配医生
- **接口URL**: `POST /api/account/assign-doctor`
- **接口用途**: 为老人分配负责医生
- **鉴权要求**: 【需登录】

**请求参数：**

Body JSON参数（ElderServiceStatusDTO）:

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| elderId | Long | 是（@NotNull） | 老人ID |
| doctorId | Long | 否 | 医生ID |
| serviceStatus | String | 否 | 服务状态 |

**响应数据：** data字段: Boolean（true=分配成功）

---

#### 2.8.11 更新服务状态
- **接口URL**: `POST /api/account/update-service-status`
- **接口用途**: 更新老人的服务状态
- **鉴权要求**: 【需登录】

**请求参数：** Body JSON参数（ElderServiceStatusDTO，同2.8.10）

**响应数据：** data字段: Boolean（true=更新成功）
