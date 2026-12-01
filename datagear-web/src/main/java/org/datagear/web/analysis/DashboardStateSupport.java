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

import javax.servlet.http.HttpServletRequest;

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
	 * 获取会话属性名。
	 * 
	 * @param dashboardId
	 * @return
	 */
	public String toSessionName(String dashboardId)
	{
		return DashboardState.class.getSimpleName() + "-" + dashboardId;
	}
}
