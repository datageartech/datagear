/*
 * Copyright 2018-present datagear.tech
 *
 * This file is part of DataGear.
 *
 * DataGear is free software: you can redistribute it and/or modify it under the terms of
 * the GNU Lesser General Public License as published by the Free Software Foundation,
 * either version 3 of the License, or (at your option) any later version.
 *
 * DataGear is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License along with DataGear.
 * If not, see <https://www.gnu.org/licenses/>.
 */

package org.datagear.analysis;

import java.io.Serializable;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.datagear.util.i18n.AbstractLabeled;
import org.datagear.util.i18n.LabelUtil;
import org.datagear.util.i18n.Labeled;
import org.datagear.util.i18n.Localizable;

/**
 * 数据标记。
 * <p>
 * 在{@linkplain Chart}中通过{@linkplain Chart#setDataSetBinds(DataSetBind[])}关联数据集时，
 * 使用{@linkplain ChartPlugin}的{@linkplain ChartPlugin#getDataSignSpec()}中定义的{@linkplain DataSignSpec#getDataSigns()
 * 数据标记}，标记数据集结构（{@linkplain DataSet}、{@linkplain DataSetField}），
 * 存储至{@linkplain DataSetBind#getDataSetSigns()}或{@linkplain DataSetBind#getFieldSigns()}中，
 * {@linkplain ChartPlugin}依据这些标记信息构建图表数据，进行图表绘制。
 * </p>
 * <p>
 * 数据标记分为两类：数据集标记、字段标记，通过{@linkplain #getTargets()}描述。
 * </p>
 * 
 * @author datagear@163.com
 *
 */
public class DataSign extends AbstractLabeled
		implements NameAware, FullnameAware, AdditionsAware, Localizable, Serializable
{
	private static final long serialVersionUID = 1L;
	
	public static final String PROPERTY_NAME = "name";
	public static final String PROPERTY_FULLNAME = "fullname";
	public static final String PROPERTY_TARGETS = "targets";
	public static final String PROPERTY_REQUIRED = "required";
	public static final String PROPERTY_MULTIPLE = "multiple";
	public static final String PROPERTY_CHILDREN = "children";
	public static final String PROPERTY_NAME_LABEL = Labeled.PROPERTY_NAME_LABEL;
	public static final String PROPERTY_DESC_LABEL = Labeled.PROPERTY_DESC_LABEL;
	public static final String PROPERTY_ADDITIONS = AdditionsAware.PROPERTY_ADDITIONS;
	public static final String PROPERTY_FIELD_MATCHER = "fieldMatcher";
	public static final String PROPERTY_SPAN = "span";

	/**
	 * 标记目标：字段
	 */
	public static final String TARGET_FIELD = "field";

	/**
	 * 标记目标：数据集
	 */
	public static final String TARGET_DATASET = "dataset";

	/**
	 * 标记目标数组：字段。
	 */
	public static final String[] TARGETS_FIELDS = new String[] { TARGET_FIELD };

	/**
	 * {@linkplain #isRequired()}默认值。
	 * <p>
	 * 已发布为图表插件规范，值禁止修改！
	 * </p>
	 */
	public static final boolean DFT_REQUIRED = true;

	/**
	 * {@linkplain #isMultiple()}默认值。
	 * <p>
	 * 已发布为图表插件规范，值禁止修改！
	 * </p>
	 */
	public static final boolean DFT_MULTIPLE = false;

	/**
	 * 名称。
	 * <p>
	 * 在一个{@linkplain DataSignSpec#getDataSigns()}中，兄弟{@linkplain DataSign}的名称应唯一。
	 * </p>
	 */
	private String name;

	/**
	 * 全名。
	 * <p>
	 * 在一个{@linkplain DataSignSpec#getDataSigns()}中，全名应唯一。
	 * </p>
	 */
	private String fullname;

	/**
	 * 标记目标。
	 * <p>
	 * 一个{@linkplain DataSign}可定义多个标记目标。
	 * </p>
	 * <p>
	 * 如果包含{@linkplain #TARGET_DATASET}，表明可标记于{@linkplain DataSet}目标；
	 * 如果包含{@linkplain #TARGET_FIELD}，表明可标记于{@linkplain DataSetField}目标。
	 * </p>
	 * <p>
	 * 注意：在{@linkplain DataSignSpec#getDataSigns()}中，只有顶级{@linkplain DataSign}才允许设置{@linkplain #TARGET_DATASET}，
	 * 后代级的{@linkplain DataSign#getTargets()}中不应包含{@linkplain #TARGET_DATASET}，以避免相关处理逻辑出错。
	 * </p>
	 * <p>
	 * 注意：标记目标功能是在{@code 5.4.0}版本支持的，在之前版本中{@linkplain DataSign}只能标记于{@linkplain DataSetField}，
	 * 因此，默认值应仅设为{@linkplain #TARGETS_FIELDS}，以兼容旧版逻辑。
	 * </p>
	 * 
	 * @since 5.4.0
	 */
	private String[] targets = TARGETS_FIELDS;

	/**
	 * 是否至少标记一个目标。
	 * <p>
	 * 当此值为{@code true}时：
	 * </p>
	 * <p>
	 * 对于{@linkplain DataSignSpec#getDataSigns()}中的顶级{@linkplain DataSign}，
	 * 如果其标记目标为{@linkplain #TARGET_DATASET}，表示在{@linkplain ChartDefinition#getDataSetBinds()}中至少要标记一个{@linkplain DataSet}目标；
	 * 如果其标记目标为{@linkplain #TARGET_FIELD}，表示在{@linkplain ChartDefinition#getDataSetBinds()}中的每一个{@linkplain DataSetBind
	 * 主件数据集绑定}中，至少要标记一个{@linkplain DataSetField}目标。
	 * </p>
	 * <p>
	 * 对于非顶级{@linkplain DataSign}，表示在其父级{@linkplain DataSign}的标记目标后代中，至少要标记一个目标。
	 * </p>
	 */
	private boolean required = DFT_REQUIRED;

	/** 是否可标记多个兄弟目标 */
	private boolean multiple = DFT_MULTIPLE;

	/**
	 * 子级{@linkplain DataSign}列表（可选）。
	 * <p>
	 * 除非子级{@linkplain DataSign}设置了{@linkplain #span}，
	 * 否则，它们只能标记于此{@linkplain DataSign}标记目标的直接子级目标。
	 * </p>
	 */
	private List<DataSign> children = null;

	/** 附加属性 */
	private Map<String, ?> additions = null;

	/**
	 * 字段匹配器，当{@linkplain #targets}里包含{@linkplain #TARGET_FIELD}时，
	 * 定义此{@linkplain DataSign}允许标记的目标。
	 * <p>
	 * 此属性主要是为交互操作界面定义的，所以这里不定义其具体类型，由操作界面环境定义。
	 * </p>
	 * 
	 * @since 6.0.0
	 * @deprecated 考虑再三，决定暂不开放此属性，因为从整体系统功能来说， 增加字段匹配器功能来限制其可绑定到的字段，反倒降低了系统灵活性，
	 *             比如：先将数据标记绑定到一个类型不匹配的字段上，然后可以在看板里将数据转换为匹配的类型。
	 *             如果采用了字段匹配器，将无法支持上述功能。后续版本考虑在{@linkplain DataSetBind}里添加虚拟字段功能后，再考虑开放此字段匹配器功能。
	 */
	@Deprecated
	private Object fieldMatcher = null;

	/**
	 * 标记跨度。
	 * <p>
	 * 当{@linkplain #getTargets()}中包含{@linkplain #TARGET_FIELD}时，设置此值表示此{@linkplain DataSign}支持跨{@linkplain DataSetField}层级标记，
	 * 即：对于父级{@linkplain DataSign}所标记的目标，此{@linkplain DataSign}可标记于其后代目标，而非必须是直接子级目标。
	 * </p>
	 * <p>
	 * 默认值应为：{@code null}，兼容旧版逻辑，同时也是常规逻辑。
	 * </p>
	 * 
	 * @since 6.2.0
	 */
	private DataSignSpan span = null;

	public DataSign()
	{
		super();
	}

	public DataSign(String name, String fullname)
	{
		super();
		this.name = name;
		this.fullname = fullname;
	}

	@Override
	public String getName()
	{
		return name;
	}

	public void setName(String name)
	{
		this.name = name;
	}

	@Override
	public String getFullname()
	{
		return fullname;
	}

	public void setFullname(String fullname)
	{
		this.fullname = fullname;
	}

	public String[] getTargets()
	{
		return targets;
	}

	public void setTargets(String[] targets)
	{
		this.targets = targets;
	}

	public boolean isRequired()
	{
		return required;
	}

	public void setRequired(boolean required)
	{
		this.required = required;
	}

	public boolean isMultiple()
	{
		return multiple;
	}

	public void setMultiple(boolean multiple)
	{
		this.multiple = multiple;
	}

	public List<DataSign> getChildren()
	{
		return children;
	}

	public void setChildren(List<DataSign> children)
	{
		this.children = children;
	}

	@Override
	public Map<String, ?> getAdditions()
	{
		return additions;
	}

	public void setAdditions(Map<String, ?> additions)
	{
		this.additions = additions;
	}

	@Deprecated
	public Object getFieldMatcher()
	{
		return fieldMatcher;
	}

	@Deprecated
	public void setFieldMatcher(Object fieldMatcher)
	{
		this.fieldMatcher = fieldMatcher;
	}

	public DataSignSpan getSpan()
	{
		return span;
	}

	public void setSpan(DataSignSpan span)
	{
		this.span = span;
	}

	/**
	 * 复制为指定{@linkplain Locale}的对象。
	 * 
	 * @param locale
	 * @return
	 */
	@Override
	public DataSign toLocale(Locale locale)
	{
		DataSign re = createEmpty();

		re.setName(this.name);
		re.setFullname(this.fullname);
		re.setTargets(this.targets);
		re.setRequired(this.required);
		re.setMultiple(this.multiple);
		re.setAdditions(this.additions);
		re.setFieldMatcher(this.fieldMatcher);
		re.setSpan(this.span);
		LabelUtil.concrete(this, re, locale);
		re.setChildren(Localizable.toLocale(this.children, locale));

		return re;
	}

	protected DataSign createEmpty()
	{
		return new DataSign();
	}

	/**
	 * 是否包含指定目标。
	 * 
	 * @param target
	 * @return
	 */
	public boolean hasTarget(String target)
	{
		if (this.targets == null)
			return false;

		for (String t : this.targets)
		{
			if (t.equals(target))
				return true;
		}

		return false;
	}

	@Override
	public String toString()
	{
		return getClass().getSimpleName() + " [name=" + name + ", fullname=" + fullname + ", targets=" + targets
				+ ", required=" + required + ", multiple=" + multiple + "]";
	}

	/**
	 * 规范目标。
	 * 
	 * @param target
	 * @param dftTarget
	 * @return
	 */
	public static String normalizeTarget(String target, String dftTarget)
	{
		if (target == null)
			return dftTarget;

		if (TARGET_FIELD.equalsIgnoreCase(target))
			return TARGET_FIELD;

		if (TARGET_DATASET.equalsIgnoreCase(target))
			return TARGET_DATASET;

		return dftTarget;
	}
}
