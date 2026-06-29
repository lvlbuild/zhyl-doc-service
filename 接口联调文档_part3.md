

---

## 3. 前后端接口差异汇总清单

| 序号 | 模块 | 接口 | 冲突类型 | 后端标准 | 前端常见传参方式 | 前端整改建议 |
|------|------|------|---------|---------|---------------|------------|
| 1 | 全局 | 所有日期时间字段 | 数据格式 | LocalDateTime → "yyyy-MM-dd'T'HH:mm:ss" ISO格式 | 前端常用时间戳(毫秒)或"yyyy-MM-dd HH:mm:ss"格式 | 前端统一使用ISO 8601格式字符串，或在axios拦截器中统一转换 |
| 2 | 全局 | 所有日期字段 | 数据格式 | LocalDate → "yyyy-MM-dd" | 前端可能传"2024/03/15"或时间戳 | 确保传递"yyyy-MM-dd"格式 |
| 3 | 全局 | 分页参数 | 参数名 | pageNum（从1开始） | 前端可能用page/pageNo/current（从0或1开始） | 统一使用pageNum，值从1开始 |
| 4 | 全局 | 分页参数 | 参数名 | pageSize | 前端可能用size/limit/per_page | 统一使用pageSize |
| 5 | 全局 | 分页响应 | 字段名 | list（数据列表字段） | 前端可能期望records/rows/items/data | 适配后端的list字段名 |
| 6 | 全局 | 分页响应 | 字段名 | pages（总页数） | 前端可能期望totalPages/pageCount | 适配后端的pages字段名 |
| 7 | 全局 | 布尔状态字段 | 数据格式 | Integer(0/1)表示状态 | 前端可能用true/false布尔值 | 使用0/1整数传递和接收 |
| 8 | 全局 | BigDecimal金额 | 数据格式 | BigDecimal(JSON为数字) | 前端可能传字符串 | 确保传递数字类型，不带引号 |
| 9 | 预警统计 | /health-alert/statistics | 传参位置 | @DateTimeFormat注解的Query参数 | 前端可能放Body中 | 必须作为URL查询参数传递，格式"yyyy-MM-dd'T'HH:mm:ss" |
| 10 | 老人管理 | /elder/risk-level/{elderId} | 传参位置 | riskLevel作为@RequestParam查询参数 | 前端可能放路径或Body中 | 使用?riskLevel=HIGH形式传递 |
| 11 | 老人管理 | /elder/emergency-contact/{elderId} | 传参位置 | emergencyContact作为@RequestParam | 前端可能放Body中 | 使用?emergencyContact=xxx形式 |
| 12 | 预警管理 | /health-alert/referral/{alertId} | 传参位置 | message作为@RequestParam | 前端可能放Body中 | 使用?message=xxx形式 |
| 13 | 认证模块 | /auth/send-sms-code | 传参位置 | phone作为@RequestParam | 前端可能放Body中 | POST请求但phone用?phone=xxx传递 |
| 14 | 认证模块 | /auth/verify-captcha | 传参位置 | captchaKey和captchaCode作为@RequestParam | 前端可能放Body中 | POST请求但参数用查询字符串传递 |
| 15 | 全局 | Token传递 | 请求头 | Header名：Authorization，值前缀：Bearer+空格 | 前端可能遗漏Bearer前缀或空格 | 确保格式为"Bearer {token}"（Bearer后有空格） |

---

## 4. 前端适配优化方案

### 4.1 Axios全局拦截器配置

```javascript
import axios from 'axios';
import { message } from 'ant-design-vue'; // 或 ElementPlus 的 ElMessage

// 创建axios实例
const request = axios.create({
  baseURL: 'http://localhost:8082/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// 请求拦截器 - 自动注入Authorization头
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器 - 统一处理响应code
request.interceptors.response.use(
  (response) => {
    const res = response.data;

    // 文件下载（Blob类型）直接返回
    if (response.config.responseType === 'blob') {
      return response;
    }

    // 业务状态码判断
    if (res.code === 200) {
      return res;
    }

    // 401 未登录/Token过期 → 跳转登录页
    if (res.code === 401) {
      localStorage.removeItem('token');
      message.error('登录已过期，请重新登录');
      window.location.href = '/login';
      return Promise.reject(new Error('未登录'));
    }

    // 403 无权限
    if (res.code === 403) {
      message.error('没有操作权限');
      return Promise.reject(new Error('无权限'));
    }

    // 其他错误
    message.error(res.message || '请求失败');
    return Promise.reject(new Error(res.message || '请求失败'));
  },
  (error) => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          localStorage.removeItem('token');
          window.location.href = '/login';
          break;
        case 403:
          message.error('没有操作权限');
          break;
        case 404:
          message.error('请求资源不存在');
          break;
        case 500:
          message.error('服务器内部错误');
          break;
        default:
          message.error(`请求失败: ${error.response.status}`);
      }
    } else {
      message.error('网络连接异常');
    }
    return Promise.reject(error);
  }
);

export default request;
```

### 4.2 日期时间统一转换

```javascript
/**
 * 日期时间工具函数
 * 后端标准格式：LocalDateTime → "yyyy-MM-dd'T'HH:mm:ss"
 *              LocalDate → "yyyy-MM-dd"
 */

/**
 * Date对象 → ISO 8601字符串（不带时区后缀）
 * @param {Date} date
 * @returns {string} "2024-03-15T10:30:00"
 */
export function dateToISO(date) {
  if (!date) return null;
  const d = new Date(date);
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  const hours = String(d.getHours()).padStart(2, '0');
  const minutes = String(d.getMinutes()).padStart(2, '0');
  const seconds = String(d.getSeconds()).padStart(2, '0');
  return `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`;
}

/**
 * 时间戳(毫秒) → ISO 8601字符串
 * @param {number} timestamp
 * @returns {string} "2024-03-15T10:30:00"
 */
export function timestampToISO(timestamp) {
  if (!timestamp) return null;
  return dateToISO(new Date(timestamp));
}

/**
 * Date对象 → 日期字符串（仅日期部分）
 * @param {Date} date
 * @returns {string} "2024-03-15"
 */
export function dateToDateStr(date) {
  if (!date) return null;
  const d = new Date(date);
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

/**
 * ISO 8601字符串 → 前端展示格式
 * @param {string} isoStr "2024-03-15T10:30:00"
 * @param {string} format 'datetime' | 'date' | 'time'
 * @returns {string}
 */
export function isoToDisplay(isoStr, format = 'datetime') {
  if (!isoStr) return '';
  const d = new Date(isoStr);
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  const hours = String(d.getHours()).padStart(2, '0');
  const minutes = String(d.getMinutes()).padStart(2, '0');
  const seconds = String(d.getSeconds()).padStart(2, '0');

  switch (format) {
    case 'date':
      return `${year}-${month}-${day}`;
    case 'time':
      return `${hours}:${minutes}:${seconds}`;
    case 'datetime':
    default:
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
  }
}

/**
 * dayjs/moment适配器（如果项目使用dayjs）
 * 统一将日期选择器的值转为后端需要的格式
 */
export function formatForBackend(dayjsObj, type = 'datetime') {
  if (!dayjsObj) return null;
  if (type === 'date') {
    return dayjsObj.format('YYYY-MM-DD');
  }
  return dayjsObj.format('YYYY-MM-DDTHH:mm:ss');
}
```

### 4.3 分页参数适配

```javascript
/**
 * 分页请求参数转换
 * 将前端组件的分页参数统一转为后端格式
 *
 * @param {Object} pagination 前端分页对象
 * @returns {Object} { pageNum, pageSize }
 */
export function toPageParams(pagination) {
  return {
    pageNum: pagination.current || pagination.pageNum || pagination.page || 1,
    pageSize: pagination.pageSize || pagination.size || pagination.limit || 10
  };
}

/**
 * 分页响应数据转换
 * 将后端PageResult转为前端分页组件需要的格式
 *
 * 后端返回格式：{ total, pageNum, pageSize, pages, list }
 *
 * @param {Object} pageResult 后端分页响应
 * @returns {Object} 前端表格组件格式
 */
export function fromPageResult(pageResult) {
  if (!pageResult) {
    return { data: [], total: 0, current: 1, pageSize: 10 };
  }
  return {
    data: pageResult.list || [],         // 数据列表
    total: pageResult.total || 0,        // 总记录数
    current: pageResult.pageNum || 1,    // 当前页码
    pageSize: pageResult.pageSize || 10, // 每页条数
    pages: pageResult.pages || 0         // 总页数
  };
}

/**
 * 使用示例：
 *
 * // 请求
 * const params = {
 *   ...toPageParams(tableState.pagination),
 *   name: searchForm.name,
 *   riskLevel: searchForm.riskLevel
 * };
 * const res = await request.get('/elder/page', { params });
 *
 * // 响应处理
 * const { data, total, current, pageSize } = fromPageResult(res.data);
 * tableState.dataSource = data;
 * tableState.pagination.total = total;
 * tableState.pagination.current = current;
 */
```

### 4.4 整数布尔值兼容

```javascript
/**
 * 整数布尔值转换工具
 * 后端使用 Integer(0/1) 表示布尔状态
 */

/**
 * Integer(0/1) → Boolean
 * @param {number|null} value 0或1
 * @returns {boolean}
 */
export function intToBool(value) {
  return value === 1;
}

/**
 * Boolean → Integer(0/1)
 * @param {boolean} value
 * @returns {number} 0或1
 */
export function boolToInt(value) {
  return value ? 1 : 0;
}

/**
 * 状态值转描述文本
 * @param {number} value 0或1
 * @param {string[]} labels [falseLabel, trueLabel]
 * @returns {string}
 */
export function statusToLabel(value, labels = ['否', '是']) {
  return value === 1 ? labels[1] : labels[0];
}

/**
 * 使用示例：
 *
 * // 展示预警处理状态
 * const handledText = statusToLabel(alert.handled, ['未处理', '已处理']);
 *
 * // 表单提交时转换
 * const formData = {
 *   ...form,
 *   status: boolToInt(form.isActive)
 * };
 */
```

### 4.5 文件下载适配（Excel导出）

```javascript
/**
 * 文件下载工具（适配Excel导出接口）
 * @param {string} url 接口路径
 * @param {Object} params 查询参数
 * @param {string} fileName 下载文件名
 */
export async function downloadFile(url, params = {}, fileName = '导出数据.xlsx') {
  try {
    const response = await request.get(url, {
      params,
      responseType: 'blob'
    });

    // 尝试从响应头获取文件名
    const contentDisposition = response.headers['content-disposition'];
    if (contentDisposition) {
      const match = contentDisposition.match(/filename\*?=(?:UTF-8'')?(.+)/i);
      if (match) {
        fileName = decodeURIComponent(match[1].replace(/['"]/g, ''));
      }
    }

    // 创建Blob并触发下载
    const blob = new Blob([response.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    });
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = fileName;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(link.href);
  } catch (error) {
    console.error('文件下载失败:', error);
    throw error;
  }
}

/**
 * 使用示例：
 *
 * // 导出老人列表
 * await downloadFile('/elder/export', { riskLevel: 'HIGH' }, '老人列表.xlsx');
 *
 * // 导出评估数据
 * await downloadFile('/assessment/export', queryParams, '健康评估.xlsx');
 */
```

---

## 附录：枚举值速查表

### 风险等级 (riskLevel)
| 值 | 描述 |
|-----|------|
| LOW | 低风险 |
| MEDIUM | 中风险 |
| HIGH | 高风险 |

### 随访计划状态 (planStatus)
| 值 | 描述 |
|-----|------|
| ACTIVE | 进行中 |
| FINISHED | 已完成 |
| CANCELLED | 已取消 |

### 预警级别 (alertLevel)
| 值 | 描述 |
|-----|------|
| INFO | 信息提示 |
| WARNING | 警告 |
| DANGER | 危险 |

### 评估类型 (assessmentType)
| 值 | 描述 |
|-----|------|
| ADL | 日常生活活动能力评估 |
| MMSE | 简易精神状态检查 |
| FALL_RISK | 跌倒风险评估 |
| NUTRITION | 营养状况评估 |
| DEPRESSION | 抑郁评估 |
| PRESSURE_SORE | 压疮风险评估 |
| PAIN | 疼痛评估 |

### 干预类型 (interventionType)
| 值 | 描述 |
|-----|------|
| MEDICATION | 药物干预 |
| DIET | 饮食干预 |
| PSYCHOLOGICAL | 心理干预 |
| REHABILITATION | 康复干预 |
| REFERRAL | 转诊 |

### 交易类型 (txType)
| 值 | 描述 |
|-----|------|
| RECHARGE | 充值 |
| CONSUME | 消费 |
| REFUND | 退款 |

---

> 文档版本：v1.0
> 最后更新：2024-03-15
> 面向对象：前端开发团队
