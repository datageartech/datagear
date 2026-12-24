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

/**
 * 数据标记跨度。
 * <p>
 * 此类用于为{@linkplain DataSign}跨层级标记目标提供支持。
 * </p>
 * 
 * @since 6.2.0
 * @author datagear@163.com
 * 
 */
public class DataSignSpan implements Serializable
{
	private static final long serialVersionUID = 1L;

	public static final String PROPERTY_COLLATERAL_MULTIPLE = "collateralMultiple";
	public static final String PROPERTY_DESCENDANT_MULTIPLE = "descendantMultiple";
	public static final String PROPERTY_GROUP = "group";

	/**
	 * {@linkplain #isCollateralMultiple()}默认值。
	 * <p>
	 * 已发布为图表插件规范，值禁止修改！
	 * </p>
	 */
	public static final boolean DFT_COLLATERAL_MULTIPLE = false;

	/**
	 * {@linkplain #isDescendantMultiple()}默认值。
	 * <p>
	 * 已发布为图表插件规范，值禁止修改！
	 * </p>
	 */
	public static final boolean DFT_DESCENDANT_MULTIPLE = false;

	/**
	 * 是否允许标记多个旁系目标。
	 * <p>
	 * 在此{@linkplain DataSign}的父级{@linkplain DataSign}标记目标范围内，
	 * 相对于此{@linkplain DataSign}的标记目标，非兄弟、非祖先、非后代的都是旁系目标，包括兄弟的后代也算旁系目标。
	 * </p>
	 */
	private boolean collateralMultiple = DFT_COLLATERAL_MULTIPLE;

	/**
	 * 是否允许标记多个后代目标。
	 * <p>
	 * 只有叶子节点{@linkplain DataSign}（其{@linkplain DataSign#getChildren()}为空）才允许此特性，
	 * 因为如果非叶子节点{@linkplain DataSign}允许的话，一个字段标记路径上可能出现多个父级{@linkplain DataSign}，导致出现歧义。
	 * </p>
	 */
	private boolean descendantMultiple = DFT_DESCENDANT_MULTIPLE;

	/**
	 * 跨度分组，属于相同分组的兄弟{@linkplain DataSign}，也必须标记与兄弟目标。
	 * <p>
	 * 对于同一个分组下的兄弟{@linkplain DataSign}，最终{@linkplain #collateralMultiple}和{@linkplain #descendantMultiple}取决于标记范围最小的那个，
	 * 即：只要有一个是{@code false}，那么其他的都应按照{@code false}处理。
	 * </p>
	 * <p>
	 * 为{@code null}表示不属于任何分组。
	 * </p>
	 */
	private String group = null;

	public DataSignSpan()
	{
		super();
	}

	public DataSignSpan(boolean collateralMultiple, boolean descendantMultiple, String group)
	{
		super();
		this.collateralMultiple = collateralMultiple;
		this.descendantMultiple = descendantMultiple;
		this.group = group;
	}

	public boolean isCollateralMultiple()
	{
		return collateralMultiple;
	}

	public void setCollateralMultiple(boolean collateralMultiple)
	{
		this.collateralMultiple = collateralMultiple;
	}

	public boolean isDescendantMultiple()
	{
		return descendantMultiple;
	}

	public void setDescendantMultiple(boolean descendantMultiple)
	{
		this.descendantMultiple = descendantMultiple;
	}

	public String getGroup()
	{
		return group;
	}

	public void setGroup(String group)
	{
		this.group = group;
	}
}
