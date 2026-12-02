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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.datagear.util.StringUtil;

/**
 * 看板页面通过JS加载实体（图表/数据集）策略。
 * 
 * @author datagear@163.com
 * 
 */
public class LoadEntityPolicy implements Serializable
{
	private static final long serialVersionUID = 1L;

	/**
	 * 全部。
	 * <p>
	 * 可加载看板创建用户有权限的所有实体。
	 * </p>
	 */
	public static final String PATTERN_ALL = "all";
	
	/**
	 * 无。
	 * <p>
	 * 不可加载任何实体。
	 * </p>
	 */
	public static final String PATTERN_NONE = "none";
	
	/**
	 * 有权限的。
	 * <p>
	 * 仅可加载打开看板用户有权限的实体。
	 * </p>
	 */
	public static final String PATTERN_PERMITTED = "permitted";
	
	/**
	 * 仅清单内的。
	 * <p>
	 * 仅可加载指定{@linkplain #entityIds}集合内的、且看板创建用户有权限的实体。
	 * </p>
	 */
	public static final String PATTERN_LIST = "list";
	
	private String pattern = PATTERN_ALL;
	
	private Set<String> entityIds = Collections.emptySet();

	public LoadEntityPolicy(String policy)
	{
		super();
		initByPolicy(policy);
	}

	public LoadEntityPolicy(String pattern, Set<String> entityIds)
	{
		super();
		this.pattern = pattern;
		this.entityIds = entityIds;
	}

	protected void initByPolicy(String policy)
	{
		// 默认应设为permitted，防止用户在看板内异步加载任意图表部件
		if (StringUtil.isEmpty(policy))
		{
			this.pattern = PATTERN_PERMITTED;
		}
		else if (PATTERN_ALL.equalsIgnoreCase(policy))
		{
			this.pattern = PATTERN_ALL;
		}
		else if (PATTERN_NONE.equalsIgnoreCase(policy))
		{
			this.pattern = PATTERN_NONE;
		}
		else if (PATTERN_PERMITTED.equalsIgnoreCase(policy))
		{
			this.pattern = PATTERN_PERMITTED;
		}
		else
		{
			List<String> widgetIdList = StringUtil.splitWithTrim(policy, ",");
			Set<String> widgetIdSet = new HashSet<String>(widgetIdList);

			this.pattern = PATTERN_LIST;
			this.entityIds = widgetIdSet;
		}
	}

	public String getPattern()
	{
		return pattern;
	}

	public void setPattern(String pattern)
	{
		this.pattern = pattern;
	}

	public Set<String> getEntityIds()
	{
		return entityIds;
	}

	public void setEntityIds(Set<String> entityIds)
	{
		this.entityIds = entityIds;
	}

	public boolean isPatternAll()
	{
		return PATTERN_ALL.equals(this.pattern);
	}
	
	public boolean isPatternNone()
	{
		return PATTERN_NONE.equals(this.pattern);
	}
	
	public boolean isPatternPermitted()
	{
		return PATTERN_PERMITTED.equals(this.pattern);
	}
	
	public boolean isPatternList()
	{
		return PATTERN_LIST.equals(this.pattern);
	}
	
	public boolean inList(String entityId)
	{
		if (StringUtil.isEmpty(entityId))
			return false;
		
		return this.entityIds.contains(entityId);
	}

	public static LoadEntityPolicy all()
	{
		return new LoadEntityPolicy(PATTERN_ALL);
	}

	public static LoadEntityPolicy none()
	{
		return new LoadEntityPolicy(PATTERN_NONE);
	}

	public static LoadEntityPolicy permitted()
	{
		return new LoadEntityPolicy(PATTERN_PERMITTED);
	}
}
