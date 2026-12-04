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

package org.datagear.analysis.support;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

import org.datagear.analysis.AbstractIdentifiable;
import org.datagear.analysis.DataSet;
import org.datagear.analysis.DataSetException;
import org.datagear.analysis.DataSetField;
import org.datagear.analysis.DataSetParam;
import org.datagear.analysis.DataSetQuery;
import org.datagear.analysis.DataSetResult;

/**
 * 不执行任何操作的{@linkplain DataSet}，通常用于占位。
 * <p>
 * 它的{@linkplain #getResult(DataSetQuery)}直接返回一个{@linkplain DataSetResult#getData()}为{@code null}的结果。
 * </p>
 * 
 * @author datagear@163.com
 *
 */
public class NoopDataSet extends AbstractIdentifiable implements DataSet, Serializable
{
	private static final long serialVersionUID = 1L;

	public NoopDataSet()
	{
		super();
	}

	public NoopDataSet(String id)
	{
		super(id);
	}

	@Override
	public String getName()
	{
		return "";
	}

	@Override
	public boolean isMutableModel()
	{
		return false;
	}

	@Override
	public List<DataSetField> getFields()
	{
		return Collections.emptyList();
	}

	@Override
	public DataSetField getField(String name)
	{
		return null;
	}

	@Override
	public List<DataSetParam> getParams()
	{
		return Collections.emptyList();
	}

	@Override
	public DataSetParam getParam(String name)
	{
		return null;
	}

	@Override
	public DataSetResult getResult(DataSetQuery query) throws DataSetException
	{
		return new DataSetResult(null);
	}
}
