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
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 数据集绑定。
 * <p>
 * 此类描述图表关联绑定的某个{@linkplain DataSet}、及相关设置信息。
 * </p>
 * <p>
 * {@linkplain #isAttachment()}为{@code false}的{@linkplain DataSetBind}称为主件数据集绑定，
 * 为{@code true}的{@linkplain DataSetBind}称为附件数据集绑定。
 * </p>
 * <p>
 * 附件数据集绑定无需设置{@linkplain #getDataSetSigns()}和{@linkplain #getFieldSigns()}，它们只用于提供附件数据，不用作渲染图表。
 * </p>
 * 
 * @author datagear@163.com
 *
 */
public class DataSetBind implements Serializable
{
	private static final long serialVersionUID = 1L;

	/** 数据集 */
	private DataSet dataSet;

	/**
	 * 数据集标记集合，集合元素是{@linkplain DataSign#getFullname()}
	 */
	private List<String> dataSetSigns = Collections.emptyList();

	/**
	 * 数据集字段标记映射表，映射名是{@linkplain DataSetField#getFullname()}，映射值是{@linkplain DataSign#getFullname()}
	 */
	private Map<String, List<String>> fieldSigns = Collections.emptyMap();

	/** 数据集别名 */
	private String alias = "";

	/** 是否附件数据集 */
	private boolean attachment = false;

	/** 数据集查询 */
	private DataSetQuery query = null;

	/** 数据集字段别名映射表 */
	private Map<String, String> fieldAliases = Collections.emptyMap();

	/** 数据集字段排序 */
	private Map<String, ? extends Number> fieldOrders = Collections.emptyMap();

	public DataSetBind()
	{
		super();
	}

	public DataSetBind(DataSet dataSet)
	{
		super();
		this.dataSet = dataSet;
	}

	public DataSet getDataSet()
	{
		return dataSet;
	}

	public void setDataSet(DataSet dataSet)
	{
		this.dataSet = dataSet;
	}

	public List<String> getDataSetSigns()
	{
		return dataSetSigns;
	}

	/**
	 * 设置{@linkplain #getDataSet()}的标记，
	 * <p>
	 * 其元素应是{@linkplain Chart#getPlugin()}的{@linkplain ChartPlugin#getDataSigns()}中
	 * {@linkplain DataSign#getTarget()}为{@linkplain DataSign#TARGET_DATASET}的{@linkplain DataSign#getFullname()}。
	 * </p>
	 * 
	 * @param dataSetSigns
	 */
	public void setDataSetSigns(List<String> dataSetSigns)
	{
		this.dataSetSigns = dataSetSigns;
	}

	public Map<String, List<String>> getFieldSigns()
	{
		return fieldSigns;
	}

	/**
	 * 设置字段标记映射表。
	 * <p>
	 * 其关键字应是{@linkplain #getDataSet()}的{@linkplain DataSetField#getFullname()}，
	 * 值元素应是{@linkplain Chart#getPlugin()}的{@linkplain ChartPlugin#getDataSigns()}中
	 * {@linkplain DataSign#getTarget()}为{@linkplain DataSign#TARGET_FIELD}的{@linkplain DataSign#getFullname()}。
	 * </p>
	 * 
	 * @param fieldSigns
	 */
	public void setFieldSigns(Map<String, List<String>> fieldSigns)
	{
		this.fieldSigns = fieldSigns;
	}

	/**
	 * 获取数据集别名。
	 * <p>
	 * 一个图表可能多次包含同一个数据集，此别名可在图表展示时用于区分显示。
	 * </p>
	 * 
	 * @return 返回{@code null}或空表示无别名
	 */
	public String getAlias()
	{
		return alias;
	}

	public void setAlias(String alias)
	{
		this.alias = alias;
	}

	/**
	 * 是否作为附件。
	 * <p>
	 * 附件数据集不用作渲染图表，不需设置数据标记，仅作为图表的附件，通常用于扩展图表功能。
	 * </p>
	 * 
	 * @return
	 */
	public boolean isAttachment()
	{
		return attachment;
	}

	public void setAttachment(boolean attachment)
	{
		this.attachment = attachment;
	}

	public DataSetQuery getQuery()
	{
		return query;
	}

	public void setQuery(DataSetQuery query)
	{
		this.query = query;
	}

	public Map<String, String> getFieldAliases()
	{
		return fieldAliases;
	}

	/**
	 * 设置字段别名。
	 * <p>
	 * 其关键字应是{@linkplain #getDataSet()}的{@linkplain DataSetField#getFullname()}。
	 * </p>
	 * 
	 * @param fieldAliases
	 */
	public void setFieldAliases(Map<String, String> fieldAliases)
	{
		this.fieldAliases = fieldAliases;
	}

	public Map<String, ? extends Number> getFieldOrders()
	{
		return fieldOrders;
	}

	/**
	 * 设置字段排序。
	 * <p>
	 * 其关键字应是{@linkplain #getDataSet()}的{@linkplain DataSetField#getFullname()}。
	 * </p>
	 * 
	 * @param fieldOrders
	 */
	public void setFieldOrders(Map<String, ? extends Number> fieldOrders)
	{
		this.fieldOrders = fieldOrders;
	}

	/**
	 * 使用{@linkplain #getQuery()}获取{@linkplain #getDataSet()}的{@linkplain DataSetResult}。
	 * 
	 * @return
	 * @throws DataSetException
	 */
	public DataSetResult getResult() throws DataSetException
	{
		return this.dataSet.getResult(this.query);
	}

	/**
	 * 获取{@linkplain #getDataSet()}的{@linkplain DataSetResult}。
	 * 
	 * @param query
	 * @return
	 * @throws DataSetException
	 */
	public DataSetResult getResult(DataSetQuery query) throws DataSetException
	{
		return this.dataSet.getResult(query);
	}
}
