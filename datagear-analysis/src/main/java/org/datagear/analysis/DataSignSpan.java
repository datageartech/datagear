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
 * 在之前版本的数据标记设计概念中，数据标记是无法支持数据集字段跨层级标记的，
 * 即：{@linkplain DataSign#getChildren()}只能标记于{@linkplain DataSetField#getFields()}，无法标记于其后代字段。
 * </p>
 * <p>
 * 此类即是为了解决上述问题而设计。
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

	/**
	 * 跨度分组，具有相同跨度分组的兄弟{@linkplain DataSign}，也必须标记于兄弟{@linkplain DataSetField}。
	 */
	private String group;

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
}
