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

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.datagear.analysis.support.html.HtmlChartWidget;
import org.datagear.analysis.support.html.HtmlTplDashboardWidgetRenderer;

/**
 * 会话中的看板信息支持类。
 * 
 * @author datagear@163.com
 *
 */
public class DashboardStateSupport
{
	public DashboardStateSupport()
	{
		super();
	}

	/**
	 * 在会话中存储{@linkplain DashboardState}。
	 * 
	 * @param request
	 * @param state
	 */
	public void setDashboardState(HttpServletRequest request, DashboardState state)
	{
		String name = toSessionName(state.getDashboardId());
		request.getSession().setAttribute(name, state);
	}

	/**
	 * 获取会话中存储的{@linkplain DashboardState}。
	 * 
	 * @param request
	 * @param dashboardId
	 * @return 返回{@code null}表示没有
	 */
	public DashboardState getDashboardState(HttpServletRequest request, String dashboardId)
	{
		String name = toSessionName(dashboardId);
		return (DashboardState) request.getSession().getAttribute(name);
	}

	/**
	 * 移除会话中存储的{@linkplain DashboardState}。
	 * 
	 * @param request
	 * @param dashboardId
	 */
	public void removeDashboardState(HttpServletRequest request, String dashboardId)
	{
		String name = toSessionName(dashboardId);
		request.getSession().removeAttribute(name);
	}

	/**
	 * 为会话中的{@linkplain DashboardState}添加图表信息。
	 * 
	 * @param request
	 * @param state
	 * @param chartWidgetIds
	 */
	public void addChartWidgetIds(HttpServletRequest request, DashboardState state,
			Collection<String> chartWidgetIds)
	{
		state.addChartWidgetIds(chartWidgetIds);

		// 无论di是否已存储至会话，这里都应再执行存储，以为可能扩展的分布式会话提供支持
		setDashboardState(request, state);
	}

	/**
	 * 为会话中的{@linkplain DashboardState}添加图表信息。
	 * 
	 * @param request
	 * @param state
	 * @param dataSetIds
	 */
	public void addLoadDataSetIds(HttpServletRequest request, DashboardState state, Collection<String> dataSetIds)
	{
		state.addLoadDataSetIds(dataSetIds);

		// 无论di是否已存储至会话，这里都应再执行存储，以为可能扩展的分布式会话提供支持
		setDashboardState(request, state);
	}

	/**
	 * 获取会话属性名。
	 * 
	 * @param dashboardId
	 * @return
	 */
	public String toSessionName(String dashboardId)
	{
		return DashboardState.class.getSimpleName() + "-" + dashboardId;
	}

	/**
	 * 获取{@linkplain HtmlChartWidget}。
	 * 
	 * @param dashboardState
	 * @param renderer
	 * @param chartOutline
	 *            允许{@code null}
	 * @return {@code null}表示未找到
	 */
	public HtmlChartWidget getChartWidget(DashboardState dashboardState, HtmlTplDashboardWidgetRenderer renderer,
			ChartOutline chartOutline)
	{
		if (chartOutline == null)
			return null;

		HtmlChartWidget chartWidget = null;

		String chartWidgetId = chartOutline.getWidgetId();

		// 是系统中定义的图表部件
		if (chartWidgetId != null)
		{
			// 必须校验有效性，避免越权访问
			boolean validChartWidgetId = dashboardState.hasChartWidgetId(chartWidgetId);
			chartWidget = (validChartWidgetId ? renderer.getHtmlChartWidget(chartWidgetId) : null);
		}
		// 客户端本地图表
		else if (chartOutline.getDataSetIds() != null)
		{
			// TODO 创建临时HtmlChartWidget
		}

		return chartWidget;
	}

	/**
	 * 获取{@linkplain HtmlChartWidget}映射表。
	 * 
	 * @param dashboardState
	 * @param renderer
	 * @param chartOutlines
	 *            允许{@code null}
	 * @return
	 */
	public Map<String, HtmlChartWidget> getChartWidgets(DashboardState dashboardState,
			HtmlTplDashboardWidgetRenderer renderer, Collection<ChartOutline> chartOutlines)
	{
		if(chartOutlines == null)
			return Collections.emptyMap();
		
		Map<String, HtmlChartWidget> chartWidgets = new HashMap<String, HtmlChartWidget>();
		
		for(ChartOutline chartOutline : chartOutlines)
		{
			if(chartOutline.getChartId() == null)
				continue;
			
			HtmlChartWidget widget = getChartWidget(dashboardState, renderer, chartOutline);

			// null忽略即可
			if (widget != null)
				chartWidgets.put(chartOutline.getChartId(), widget);
		}

		return chartWidgets;
	}

	/**
	 * 获取{@linkplain HtmlChartWidget}映射表。
	 * 
	 * @param dashboardState
	 * @param renderer
	 * @param form
	 *            允许{@code null}
	 * @return
	 */
	public Map<String, HtmlChartWidget> getChartWidgets(DashboardState dashboardState,
			HtmlTplDashboardWidgetRenderer renderer, DashboardQueryForm form)
	{
		if (form == null)
			return Collections.emptyMap();
		
		return getChartWidgets(dashboardState, renderer, form.getChartOutlines());
	}
}
