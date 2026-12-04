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

package org.datagear.analysis.support.html;

import org.datagear.util.i18n.Label;

/**
 * 不渲染任何内容的{@linkplain HtmlChartPlugin}，通常用于占位。
 * 
 * @author datagear@163.com
 *
 */
public class NoopHtmlChartPlugin extends HtmlChartPlugin
{
	private static final long serialVersionUID = 1L;

	public static final HtmlChartPlugin INSTANCE = new NoopHtmlChartPlugin();

	public NoopHtmlChartPlugin()
	{
		this(NoopHtmlChartPlugin.class.getName());
	}

	public NoopHtmlChartPlugin(String id)
	{
		super(id, new Label("NOOP"), null, HtmlChartPluginScriptObjectWriter.INSTANCE,
				HtmlRenderContextScriptObjectWriter.INSTANCE, HtmlChartScriptObjectWriter.INSTANCE);
		super.setRenderer(buildJsChartRenderer());
	}

	protected StringJsChartRenderer buildJsChartRenderer()
	{
		return new StringJsChartRenderer(JsChartRenderer.CODE_TYPE_OBJECT, //
				"{ render: function(){}, update: function(){} }");
	}
}
