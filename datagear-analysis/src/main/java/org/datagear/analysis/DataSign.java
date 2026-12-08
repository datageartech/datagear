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
 * 在{@linkplain Chart}中通过{@linkplain Chart#setDataSetBinds(DataSetBind[])}关联绑定数据集时，
 * 使用{@linkplain ChartPlugin}提供的{@linkplain ChartPlugin#getDataSigns()}标记，
 * 使用此类标记{@linkplain DataSet}、{@linkplain DataSetField}，{@linkplain ChartPlugin}则依据它们构建图表数据，进行图表绘制。
 * </p>
 * <p>
 * 数据标记分为两类：数据集标记、字段标记，通过{@linkplain #getTargets()}区分。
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

	/** 名称 */
	private String name;

	/** 全名 */
	private String fullname;

	/**
	 * 标记目标。
	 * <p>
	 * 一个{@linkplain DataSign}可定义多个标记目标。
	 * </p>
	 * <p>
	 * 如果包含{@linkplain #TARGET_DATASET}，表明可标记于{@linkplain DataSetBind#getDataSetSigns()}；
	 * 如果包含{@linkplain #TARGET_FIELD}，表明可标记于{@linkplain DataSetBind#getFieldSigns()}。
	 * </p>
	 * <p>
	 * 注意：标记目标功能是在{@code 5.4.0}版本支持的，在之前版本中{@linkplain DataSign}只能应用于{@linkplain DataSetBind#getFieldSigns()}，
	 * 因此，默认值应仅设为{@linkplain #TARGETS_FIELDS}，以兼容旧版逻辑。
	 * </p>
	 * 
	 * @since 5.4.0
	 */
	private String[] targets = TARGETS_FIELDS;

	/** 数据集是否必须有此标记 */
	private boolean required;

	/** 数据集是否可有多个此标记 */
	private boolean multiple;

	/**
	 * 子级{@linkplain DataSign}（可选），
	 * 它们应只标记于已经标记过此{@linkplain DataSign}的{@linkplain DataSetBind#getDataSet()}所包含的{@linkplain DataSetField}。
	 */
	private List<DataSign> children = null;

	/** 附加属性 */
	private Map<String, ?> additions = null;

	/**
	 * 字段匹配器，当{@linkplain #targets}里包含{@linkplain #TARGET_FIELD}时，
	 * 定义此{@linkplain DataSign}允许绑定的{@linkplain DataSetField}。
	 * <p>
	 * 此属性主要是为交互操作界面定义的，所以这里不定义其具体类型，由操作界面环境定义。
	 * </p>
	 * 
	 * @since 6.0.0
	 * @deprecated 此属性是6.0.0版本新增的，考虑再三，决定暂不开放，因为从整体系统功能来说，
	 *             增加字段匹配器功能来限制其可绑定到的字段，反倒降低了系统灵活性，
	 *             比如：先将数据标记绑定到一个类型不匹配的字段上，然后可以在看板里将数据转换为匹配的类型。
	 *             如果采用了字段匹配器，将无法支持上述功能。后续版本考虑在{@linkplain DataSetBind}里添加虚拟字段功能后，再考虑开放此字段匹配器功能。
	 */
	@Deprecated
	private Object fieldMatcher = null;

	/**
	 * 标记跨度。
	 * <p>
	 * 当{@linkplain #getTargets()}中包含{@linkplain #TARGET_FIELD}时，设置此值表示此{@linkplain DataSign}支持跨{@linkplain DataSetField}层级标记，
	 * 即：第{@code i}层的{@linkplain DataSign}，可标记于第{@code i}及其后代层级的{@linkplain DataSetField}。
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

	public DataSign(String name, String fullname, boolean required, boolean multiple)
	{
		this(name, fullname, TARGETS_FIELDS, required, multiple);
	}

	public DataSign(String name, String fullname, String[] targets, boolean required, boolean multiple)
	{
		super();
		this.name = name;
		this.fullname = fullname;
		this.targets = targets;
		this.required = required;
		this.multiple = multiple;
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
