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
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.datagear.analysis.Chart;
import org.datagear.analysis.support.ChartWidget;
import org.datagear.analysis.support.html.HtmlTplDashboard;
import org.datagear.util.StringUtil;

/**
 * 看板状态。
 * 
 * @author datagear@163.com
 *
 */
public class DashboardState implements Serializable
{
	private static final long serialVersionUID = 1L;

	/** 看板ID */
	private final String dashboardId;

	/** 看板部件ID */
	private final String dashboardWidgetId;

	/** 加载图表策略 */
	private final LoadEntityPolicy loadChartPolicy;

	/** 图表部件ID集合 */
	private final Set<String> chartWidgetIds = new HashSet<String>();

	private final boolean showForEdit;

	public DashboardState(HtmlTplDashboard dashboard, boolean showForEdit)
	{
		this.dashboardId = dashboard.getId();
		this.dashboardWidgetId = dashboard.getWidget().getId();
		this.loadChartPolicy = toLoadChartPolicy(dashboard.getLoadChartPolicy());

		if (dashboard.hasChart())
		{
			List<Chart> charts = dashboard.getCharts();
			for (Chart chart : charts)
			{
				String widgetId = ChartWidget.getChartWidgetId(chart);
				if (!StringUtil.isEmpty(widgetId))
					this.chartWidgetIds.add(widgetId);
			}
		}

		this.showForEdit = showForEdit;
	}

	public String getDashboardId()
	{
		return dashboardId;
	}

	public String getDashboardWidgetId()
	{
		return dashboardWidgetId;
	}

	/**
	 * @return 可能为{@code null}
	 */
	public LoadEntityPolicy getLoadChartPolicy()
	{
		return loadChartPolicy;
	}

	public synchronized Set<String> getChartWidgetIds()
	{
		return Collections.unmodifiableSet(this.chartWidgetIds);
	}

	public boolean isShowForEdit()
	{
		return showForEdit;
	}

	public synchronized boolean hasChartWidgetId(String chartWidgetId)
	{
		if (StringUtil.isEmpty(chartWidgetId))
			return false;

		return this.chartWidgetIds.contains(chartWidgetId);
	}

	public synchronized boolean addChartWidgetId(String chartWidgetId)
	{
		if (StringUtil.isEmpty(chartWidgetId))
			return false;

		return this.chartWidgetIds.add(chartWidgetId);
	}

	public synchronized void addChartWidgetIds(Collection<String> chartWidgetIds)
	{
		for (String chartWidgetId : chartWidgetIds)
		{
			if (!StringUtil.isEmpty(chartWidgetId))
				this.chartWidgetIds.addAll(chartWidgetIds);
		}
	}

	protected LoadEntityPolicy toLoadChartPolicy(String loadChartPolicy)
	{
		return new LoadEntityPolicy(loadChartPolicy);
	}
}