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
 * 此类用于为{@linkplain DataSign}跨层级标记{@linkplain DataSetField}提供支持。
 * </p>
 * 
 * @since 6.2.0
 * @author datagear@163.com
 * 
 */
public class DataSignSpan implements Serializable
{
	private static final long serialVersionUID = 1L;

	public static final String PROPERTY_GROUP = "group";
	public static final String PROPERTY_BREADTH_MULTIPLE = "breadthMultiple";
	public static final String PROPERTY_DEPTH_MULTIPLE = "depthMultiple";

	/**
	 * {@linkplain #isBreadthMultiple()}默认值。
	 * <p>
	 * 已发布为图表插件规范，值禁止修改！
	 * </p>
	 */
	public static final boolean DFT_BREADTH_MULTIPLE = false;

	/**
	 * {@linkplain #isDepthMultiple()}默认值。
	 * <p>
	 * 已发布为图表插件规范，值禁止修改！
	 * </p>
	 */
	public static final boolean DFT_DEPTH_MULTIPLE = false;

	/**
	 * 跨度分组，具有相同跨度分组的兄弟{@linkplain DataSign}，也必须标记于兄弟{@linkplain DataSetField}。
	 * <p>
	 * 为{@code null}表示不属于任何分组。
	 * </p>
	 */
	private String group = null;

	/**
	 * 是否允许在广度范围内标记多个目标。
	 */
	private boolean breadthMultiple = DFT_BREADTH_MULTIPLE;

	/**
	 * 是否允许在深度范围内标记多个目标。
	 */
	private boolean depthMultiple = DFT_DEPTH_MULTIPLE;

	public DataSignSpan()
	{
		super();
	}

	public DataSignSpan(String group)
	{
		super();
		this.group = group;
	}

	public String getGroup()
	{
		return group;
	}

	public void setGroup(String group)
	{
		this.group = group;
	}

	public boolean isBreadthMultiple()
	{
		return breadthMultiple;
	}

	public void setBreadthMultiple(boolean breadthMultiple)
	{
		this.breadthMultiple = breadthMultiple;
	}

	public boolean isDepthMultiple()
	{
		return depthMultiple;
	}

	public void setDepthMultiple(boolean depthMultiple)
	{
		this.depthMultiple = depthMultiple;
	}
}
