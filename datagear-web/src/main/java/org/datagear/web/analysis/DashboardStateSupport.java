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

import org.datagear.analysis.DataSet;
import org.datagear.analysis.DataSetBind;
import org.datagear.analysis.support.NoopDataSet;
import org.datagear.analysis.support.html.HtmlChartWidget;
import org.datagear.analysis.support.html.HtmlTplDashboardWidgetRenderer;
import org.datagear.analysis.support.html.NoopHtmlChartPlugin;
import org.datagear.management.service.DataSetEntityService;
import org.datagear.util.IDUtil;
import org.datagear.util.StringUtil;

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
	 * @param dataSetEntityService
	 * @param chartOutline
	 *            允许{@code null}
	 * @return {@code null}表示未找到
	 */
	public HtmlChartWidget getChartWidget(DashboardState dashboardState, HtmlTplDashboardWidgetRenderer renderer,
			DataSetEntityService dataSetEntityService, ChartOutline chartOutline)
	{
		if (chartOutline == null)
			return null;

		HtmlChartWidget chartWidget = null;

		String chartWidgetId = chartOutline.getWidgetId();

		// 是系统中定义的图表部件
		if (chartWidgetId != null)
		{
			// 必须校验有效性，避免越权访问
			boolean valid = dashboardState.hasChartWidgetId(chartWidgetId);
			chartWidget = (valid ? renderer.getHtmlChartWidget(chartWidgetId) : null);
		}
		// 客户端本地图表
		else if (chartOutline.getDataSetIds() != null)
		{
			chartWidget = createTmpHtmlChartWidget(dashboardState, dataSetEntityService, chartOutline);
		}
		
		return chartWidget;
	}

	/**
	 * 获取{@linkplain HtmlChartWidget}映射表。
	 * 
	 * @param dashboardState
	 * @param renderer
	 * @param dataSetEntityService
	 * @param chartOutlines
	 *            允许{@code null}
	 * @return
	 */
	public Map<String, HtmlChartWidget> getChartWidgets(DashboardState dashboardState,
			HtmlTplDashboardWidgetRenderer renderer, DataSetEntityService dataSetEntityService,
			Collection<ChartOutline> chartOutlines)
	{
		if(chartOutlines == null)
			return Collections.emptyMap();
		
		Map<String, HtmlChartWidget> chartWidgets = new HashMap<String, HtmlChartWidget>();
		
		for(ChartOutline chartOutline : chartOutlines)
		{
			if(chartOutline.getChartId() == null)
				continue;
			
			HtmlChartWidget widget = getChartWidget(dashboardState, renderer, dataSetEntityService, chartOutline);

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
	 * @param dataSetEntityService
	 * @param form
	 *            允许{@code null}
	 * @return
	 */
	public Map<String, HtmlChartWidget> getChartWidgets(DashboardState dashboardState,
			HtmlTplDashboardWidgetRenderer renderer, DataSetEntityService dataSetEntityService, DashboardQueryForm form)
	{
		if (form == null)
			return Collections.emptyMap();
		
		return getChartWidgets(dashboardState, renderer, dataSetEntityService, form.getChartOutlines());
	}

	/**
	 * 创建临时{@linkplain HtmlChartWidget}。
	 * <p>
	 * 此方法应尽量不产生异常，以免破坏客户端整体请求。
	 * </p>
	 * 
	 * @param dashboardState
	 * @param dataSetEntityService
	 * @param chartOutline
	 * @return {@code null}表示未创建
	 */
	protected HtmlChartWidget createTmpHtmlChartWidget(DashboardState dashboardState,
			DataSetEntityService dataSetEntityService, ChartOutline chartOutline)
	{
		String[] dataSetIds = chartOutline.getDataSetIds();

		if (dataSetIds == null)
			dataSetIds = new String[0];

		DataSetBind[] dataSetBinds = new DataSetBind[dataSetIds.length];
		
		for (int i = 0; i < dataSetIds.length; i++)
		{
			String dataSetId = dataSetIds[i];
			DataSet dataSet = null;

			if (StringUtil.isEmpty(dataSetId))
			{
				dataSet = null;
			}
			else
			{
				// 必须校验有效性，避免越权访问
				boolean valid = dashboardState.hasLoadDataSetId(dataSetId);

				// 只要出现无效，应直接返回null
				if (!valid)
					return null;
				else
				{
					dataSet = dataSetEntityService.getDataSet(dataSetId);
				}
			}

			if (dataSet == null)
				dataSet = createPlaceholderDataSet(dataSetId);

			DataSetBind dataSetBind = createDataSetBind(dataSet);
			dataSetBinds[i] = dataSetBind;
		}

		HtmlChartWidget widget = new HtmlChartWidget("TMPWIDGET" + IDUtil.randomIdOnTime20(), "TMP", dataSetBinds,
				NoopHtmlChartPlugin.INSTANCE);
		return widget;
	}

	protected DataSetBind createDataSetBind(DataSet dataSet)
	{
		return new DataSetBind(dataSet);
	}

	protected DataSet createPlaceholderDataSet(String id)
	{
		return new NoopDataSet(id);
	}
}
