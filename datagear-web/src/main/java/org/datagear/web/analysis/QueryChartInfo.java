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

package org.datagear.web.analysis;

import java.io.Serializable;

import org.datagear.analysis.DataSet;
import org.datagear.analysis.support.ChartWidget;

/**
 * 执行查询图表的信息。
 * 
 * @author datagear@163.com
 *
 */
public class QueryChartInfo implements Serializable
{
	private static final long serialVersionUID = 1L;

	/**
	 * 部件ID，即{@linkplain ChartWidget#getId()}，为{@code null}表示图表是客户端本地创建的，没有对应的部件ID。
	 */
	private String widgetId = null;

	/**
	 * 当{@linkplain #widgetId}为{@code null}时，客户端本地图表引用的{@linkplain DataSet#getId()}数组。
	 * <p>
	 * 数组的某个元素为{@code null}时，表示未引用{@linkplain DataSet}。
	 * </p>
	 */
	private String[] dataSetIds = null;

	public QueryChartInfo()
	{
		super();
	}

	public QueryChartInfo(String widgetId)
	{
		super();
		this.widgetId = widgetId;
	}

	public QueryChartInfo(String widgetId, String[] dataSetIds)
	{
		super();
		this.widgetId = widgetId;
		this.dataSetIds = dataSetIds;
	}

	public String getWidgetId()
	{
		return widgetId;
	}

	public void setWidgetId(String widgetId)
	{
		this.widgetId = widgetId;
	}

	public String[] getDataSetIds()
	{
		return dataSetIds;
	}

	public void setDataSetIds(String[] dataSetIds)
	{
		this.dataSetIds = dataSetIds;
	}
}
