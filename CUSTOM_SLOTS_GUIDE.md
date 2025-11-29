# 自定义饰品槽位指南

## 槽位定义结构

Trinkets API 使用数据文件来定义槽位，文件路径格式为：
```
data/trinkets/slots/{slot_group}/{slot_name}.json
```

### 参数说明

- **slot_group**: 槽位组名称（可以是任意字符串，如 "dtrinkets", "custom", "my_mod" 等）
- **slot_name**: 槽位名称（可以是任意字符串，如 "artifact", "talisman" 等）

## 创建自定义槽位的步骤

### 1. 创建槽位定义文件

在 `src/main/resources/data/trinkets/slots/{你的槽位组}/{你的槽位名}.json` 创建文件：

```json
{
	"icon": "d-trinkets:gui/slots/{槽位名}",
	"order": 100,
	"amount": 1,
	"validator_predicates": [
		"trinkets:tag"
	],
	"tooltip_predicates": [
		"trinkets:tag"
	]
}
```

**参数说明：**
- `icon`: 槽位图标资源路径（可选，如果不提供会使用默认图标）
- `order`: 槽位显示顺序（数字越小越靠前）
- `amount`: 该槽位的数量（可以装备多少个物品）
- `validator_predicates`: 验证器，用于验证哪些物品可以放入
- `tooltip_predicates`: 提示器，用于显示提示信息

### 2. 创建 Trinkets 标签

在 `src/main/resources/data/trinkets/tags/items/{你的槽位名}.json` 创建文件：

```json
{
	"replace": false,
	"values": [
		"#d-trinkets:{你的槽位名复数}"
	]
}
```

这个标签告诉 Trinkets 哪些物品可以放入该槽位。

### 3. 创建模组标签

在 `src/main/resources/data/d-trinkets/tags/items/{你的槽位名复数}.json` 创建文件：

```json
{
	"replace": false,
	"values": [
		"d-trinkets:example_item"
	]
}
```

这个标签用于将你的物品添加到槽位中。当你创建饰品物品后，将其 ID 添加到 `values` 数组中。

### 4. 添加语言翻译

在语言文件中添加翻译：

**zh_cn.json:**
```json
{
	"slot.trinkets.{槽位组}.{槽位名}": "槽位显示名称"
}
```

**en_us.json:**
```json
{
	"slot.trinkets.{槽位组}.{槽位名}": "Slot Display Name"
}
```

## 示例

当前模组已创建了三个自定义槽位：

1. **神器槽位** (`dtrinkets/artifact`)
   - 文件：`data/trinkets/slots/dtrinkets/artifact.json`
   - 数量：1个
   - 标签：`#d-trinkets:artifacts`

2. **护身符槽位** (`dtrinkets/talisman`)
   - 文件：`data/trinkets/slots/dtrinkets/talisman.json`
   - 数量：2个
   - 标签：`#d-trinkets:talismans`

3. **徽章槽位** (`dtrinkets/emblem`)
   - 文件：`data/trinkets/slots/dtrinkets/emblem.json`
   - 数量：1个
   - 标签：`#d-trinkets:emblems`

## 添加物品到槽位

当你创建了饰品物品后，需要将其添加到对应的标签中：

例如，如果你创建了一个神器物品 `d-trinkets:power_artifact`，需要将其添加到：
`data/d-trinkets/tags/items/artifacts.json`：

```json
{
	"replace": false,
	"values": [
		"d-trinkets:power_artifact"
	]
}
```

这样该物品就可以装备到神器槽位中了。

