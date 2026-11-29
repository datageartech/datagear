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

package org.datagear.management.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.session.SqlSessionFactory;
import org.datagear.management.domain.DtbsSourceGuard;
import org.datagear.management.domain.User;
import org.datagear.management.service.DtbsSourceGuardService;
import org.datagear.management.util.DtbsSourceGuardChecker;
import org.datagear.management.util.GuardEntity;
import org.datagear.management.util.Query;
import org.datagear.management.util.dialect.MbSqlDialect;
import org.datagear.util.LastModifiedState;
import org.mybatis.spring.SqlSessionTemplate;

/**
 * {@linkplain DtbsSourceGuardService}实现类。
 * 
 * @author datagear@163.com
 *
 */
public class DtbsSourceGuardServiceImpl extends AbstractMybatisEntityService<String, DtbsSourceGuard>
		implements DtbsSourceGuardService
{
	protected static final String SQL_NAMESPACE = DtbsSourceGuard.class.getName();

	protected static final String LAST_MODIFIED_NAME = DtbsSourceGuardService.class.getName();

	private DtbsSourceGuardChecker dtbsSourceGuardChecker = new DtbsSourceGuardChecker();

	private LastModifiedState lastModifiedState = LastModifiedState.NOOP;

	private volatile List<DtbsSourceGuard> _dtbsSourceGuards = null;

	public DtbsSourceGuardServiceImpl()
	{
		super();
	}

	public DtbsSourceGuardServiceImpl(SqlSessionFactory sqlSessionFactory, MbSqlDialect dialect,
			LastModifiedState lastModifiedState)
	{
		super(sqlSessionFactory, dialect);
		this.lastModifiedState = lastModifiedState;
	}

	public DtbsSourceGuardServiceImpl(SqlSessionTemplate sqlSessionTemplate, MbSqlDialect dialect,
			LastModifiedState lastModifiedState)
	{
		super(sqlSessionTemplate, dialect);
		this.lastModifiedState = lastModifiedState;
	}

	public DtbsSourceGuardChecker getDtbsSourceGuardChecker()
	{
		return dtbsSourceGuardChecker;
	}

	public void setDtbsSourceGuardChecker(DtbsSourceGuardChecker dtbsSourceGuardChecker)
	{
		this.dtbsSourceGuardChecker = dtbsSourceGuardChecker;
	}

	public LastModifiedState getLastModifiedState()
	{
		return lastModifiedState;
	}

	public void setLastModifiedState(LastModifiedState lastModifiedState)
	{
		this.lastModifiedState = lastModifiedState;
	}

	@Override
	public boolean isPermitted(GuardEntity guardEntity)
	{
		this.lastModifiedState.syncStateOr((this._dtbsSourceGuards == null), () ->
		{
			refreshDtbsSourceGuards();
		});

		return this.dtbsSourceGuardChecker.isPermitted(this._dtbsSourceGuards, guardEntity);
	}

	@Override
	public boolean isPermitted(User user, GuardEntity guardEntity)
	{
		if (user.isAdmin())
			return true;

		return this.isPermitted(guardEntity);
	}

	@Override
	protected boolean update(DtbsSourceGuard entity, Map<String, Object> params)
	{
		boolean re = super.update(entity, params);
		updateDtbsSourceGuardsLastModified();

		return re;
	}

	@Override
	protected boolean deleteById(String id, Map<String, Object> params)
	{
		boolean re = super.deleteById(id, params);
		updateDtbsSourceGuardsLastModified();

		return re;
	}

	@Override
	protected void add(DtbsSourceGuard entity, Map<String, Object> params)
	{
		super.add(entity, params);
		updateDtbsSourceGuardsLastModified();
	}

	@Override
	protected String getSqlNamespace()
	{
		return SQL_NAMESPACE;
	}

	protected void updateDtbsSourceGuardsLastModified()
	{
		this.lastModifiedState.updateNow(false);
	}

	protected void refreshDtbsSourceGuards()
	{
		List<DtbsSourceGuard> dtbsSourceGuards = query("getAll", new Query(), buildParamMap(), true);
		DtbsSourceGuard.sortByPriority(dtbsSourceGuards);
		this._dtbsSourceGuards = Collections.unmodifiableList(new ArrayList<DtbsSourceGuard>(dtbsSourceGuards));
	}
}
