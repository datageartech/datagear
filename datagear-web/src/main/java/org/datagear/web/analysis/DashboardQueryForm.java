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
import java.util.Collections;
import java.util.Map;

import org.datagear.analysis.DashboardQuery;

/**
 * 看板查询表单。
 * 
 * @author datagear@163.com
 *
 */
public class DashboardQueryForm implements Serializable
{
	private static final long serialVersionUID = 1L;

	/** 看板ID */
	private String dashboardId;

	private DashboardQuery dashboardQuery = new DashboardQuery();

	/** 图表信息 */
	private Map<String, QueryChartInfo> chartInfos = Collections.emptyMap();

	public DashboardQueryForm()
	{
		super();
	}

	public DashboardQueryForm(String dashboardId)
	{
		super();
		this.dashboardId = dashboardId;
	}

	public DashboardQueryForm(String dashboardId, DashboardQuery dashboardQuery, Map<String, QueryChartInfo> chartInfos)
	{
		super();
		this.dashboardId = dashboardId;
		this.dashboardQuery = dashboardQuery;
		this.chartInfos = chartInfos;
	}

	public String getDashboardId()
	{
		return dashboardId;
	}

	public void setDashboardId(String dashboardId)
	{
		this.dashboardId = dashboardId;
	}

	public DashboardQuery getDashboardQuery()
	{
		return dashboardQuery;
	}

	public void setDashboardQuery(DashboardQuery dashboardQuery)
	{
		this.dashboardQuery = dashboardQuery;
	}

	public Map<String, QueryChartInfo> getChartInfos()
	{
		return chartInfos;
	}

	public void setChartInfos(Map<String, QueryChartInfo> chartInfos)
	{
		this.chartInfos = chartInfos;
	}
}
