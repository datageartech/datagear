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

	/**
	 * 跨度分组，具有相同跨度分组的兄弟{@linkplain DataSign}，也必须标记于兄弟{@linkplain DataSetField}。
	 */
	private String group = null;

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
