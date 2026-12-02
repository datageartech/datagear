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
 * 图表概要。
 * 
 * @author datagear@163.com
 *
 */
public class ChartOutline implements Serializable
{
	private static final long serialVersionUID = 1L;

	/** 图表ID */
	private String chartId;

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

	public ChartOutline()
	{
		super();
	}

	public ChartOutline(String chartId, String widgetId)
	{
		super();
		this.chartId = chartId;
		this.widgetId = widgetId;
	}

	public ChartOutline(String chartId, String[] dataSetIds)
	{
		super();
		this.chartId = chartId;
		this.dataSetIds = dataSetIds;
	}

	public String getChartId()
	{
		return chartId;
	}

	public void setChartId(String chartId)
	{
		this.chartId = chartId;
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
