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

package org.datagear.util;

/**
 * 指定名称标识的最新修改时间状态。
 * 
 * @author datagear@163.com
 *
 */
public class LastModifiedState
{
	/**
	 * 空{@linkplain LastModifiedState}实现，不执行任何操作。
	 */
	public static final LastModifiedState NOOP = new NoopLastModifiedState();

	private LastModifiedService lastModifiedService = null;

	private String lastModifiedName = null;

	/** 同步状态的时间 */
	private volatile long syncLastModified = LastModifiedService.LAST_MODIFIED_UNSET;

	public LastModifiedState()
	{
		super();
	}

	public LastModifiedState(LastModifiedService lastModifiedService, String lastModifiedName)
	{
		super();
		this.lastModifiedService = lastModifiedService;
		this.lastModifiedName = lastModifiedName;
	}

	public LastModifiedService getLastModifiedService()
	{
		return lastModifiedService;
	}

	public void setLastModifiedService(LastModifiedService lastModifiedService)
	{
		this.lastModifiedService = lastModifiedService;
	}

	public String getLastModifiedName()
	{
		return lastModifiedName;
	}

	public void setLastModifiedName(String lastModifiedName)
	{
		this.lastModifiedName = lastModifiedName;
	}

	public long getSyncLastModified()
	{
		return syncLastModified;
	}

	protected void setSyncLastModified(long syncLastModified)
	{
		this.syncLastModified = syncLastModified;
	}

	/**
	 * 获取最新修改时间。
	 * 
	 * @return
	 */
	public long value()
	{
		if (!isActive())
			return LastModifiedService.LAST_MODIFIED_UNSET;

		return this.lastModifiedService.getLastModified(this.lastModifiedName);
	}

	/**
	 * 更新最新修改时间。
	 * 
	 * @param syncState
	 *            是否已同步状态
	 */
	public void updateNow(boolean syncState)
	{
		if (!isActive())
			return;

		long syncLastModified = this.lastModifiedService.setLastModifiedNow(this.lastModifiedName);

		if (syncState)
			setSyncLastModified(syncLastModified);
	}

	/**
	 * 更新最新修改时间。
	 * 
	 * @param lastModified
	 * @param syncState
	 *            是否已同步状态
	 */
	public void update(long lastModified, boolean syncState)
	{
		if (!isActive())
			return;

		this.lastModifiedService.setLastModified(this.lastModifiedName, lastModified);

		if (syncState)
			setSyncLastModified(syncLastModified);
	}

	/**
	 * 当最新修改时间有变化时，同步状态。
	 * 
	 * @param runnable
	 *            同步状态要执行的操作
	 * @return {@code true} 已执行；{@code false} 未执行。
	 */
	public boolean syncState(Runnable runnable)
	{
		if (!isActive())
			return false;

		long lastModified = this.lastModifiedService.getLastModified(this.lastModifiedName);

		if (lastModified == this.syncLastModified)
			return false;

		runnable.run();
		setSyncLastModified(lastModified);
		return true;
	}

	/**
	 * 当最新修改时间有变化或者{@code sync}为{@code true}时，同步状态。
	 * 
	 * @param sync
	 * @param runnable
	 *            同步状态要执行的操作
	 * @return {@code true} 已执行；{@code false} 未执行。
	 */
	public boolean syncStateOr(boolean sync, Runnable runnable)
	{
		boolean hasSync = syncState(runnable);

		if (!hasSync && sync)
		{
			runnable.run();
			hasSync = true;
		}

		return hasSync;
	}

	protected boolean isActive()
	{
		return (this.lastModifiedService != null && !StringUtil.isEmpty(this.lastModifiedName));
	}

	private static final class NoopLastModifiedState extends LastModifiedState
	{
		public NoopLastModifiedState()
		{
			super(null, null);
		}

		@Override
		public void setLastModifiedService(LastModifiedService lastModifiedService)
		{
			throw new UnsupportedOperationException();
		}

		@Override
		public void setLastModifiedName(String lastModifiedName)
		{
			throw new UnsupportedOperationException();
		}
	}
}
