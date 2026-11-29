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

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock.ReadLock;
import java.util.concurrent.locks.ReentrantReadWriteLock.WriteLock;

import org.datagear.analysis.ChartPlugin;
import org.datagear.analysis.ChartPluginManager;
import org.datagear.util.LastModifiedState;

/**
 * 并发{@linkplain ChartPluginManager}。
 * <p>
 * 此类是线程安全的。
 * </p>
 * 
 * @author datagear@163.com
 *
 */
public class ConcurrentChartPluginManager extends AbstractChartPluginManager
{
	private LastModifiedState lastModifiedState = LastModifiedState.NOOP;

	protected ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

	public ConcurrentChartPluginManager()
	{
		super();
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
	public boolean isRegisterable(ChartPlugin chartPlugin)
	{
		syncInternalState();

		ReadLock readLock = this.lock.readLock();

		try
		{
			readLock.lock();

			return super.isRegisterable(chartPlugin);
		}
		finally
		{
			readLock.unlock();
		}
	}

	@Override
	public boolean register(ChartPlugin chartPlugin)
	{
		syncInternalState();

		WriteLock writeLock = this.lock.writeLock();

		try
		{
			writeLock.lock();

			boolean re = registerChartPlugin(chartPlugin, false);

			if (re)
				syncLastModified();

			return re;
		}
		finally
		{
			writeLock.unlock();
		}
	}

	@Override
	public ChartPlugin[] remove(String... ids)
	{
		syncInternalState();

		WriteLock writeLock = this.lock.writeLock();

		try
		{
			writeLock.lock();

			ChartPlugin[] re = removeChartPlugins(ids);
			syncLastModified();

			return re;
		}
		finally
		{
			writeLock.unlock();
		}
	}

	@Override
	public ChartPlugin get(String id)
	{
		syncInternalState();

		ReadLock readLock = this.lock.readLock();

		try
		{
			readLock.lock();

			return getChartPlugin(id);
		}
		finally
		{
			readLock.unlock();
		}
	}

	@Override
	public <T extends ChartPlugin> List<T> getAll(Class<? super T> chartPluginType)
	{
		return getAll(chartPluginType, null);
	}

	@Override
	public <T extends ChartPlugin> List<T> getAll(Class<? super T> chartPluginType, Comparator<T> comparator)
	{
		syncInternalState();

		ReadLock readLock = this.lock.readLock();

		try
		{
			readLock.lock();

			return findChartPlugins(chartPluginType, comparator);
		}
		finally
		{
			readLock.unlock();
		}
	}

	@Override
	public List<ChartPlugin> getAll()
	{
		return getAll((Comparator<ChartPlugin>) null);
	}

	@Override
	public List<ChartPlugin> getAll(Comparator<ChartPlugin> comparator)
	{
		syncInternalState();

		ReadLock readLock = this.lock.readLock();

		try
		{
			readLock.lock();

			return getAllChartPlugins(comparator);
		}
		finally
		{
			readLock.unlock();
		}
	}

	@Override
	public long getLastModified()
	{
		return this.lastModifiedState.value();
	}

	protected void syncLastModified(long lastModified)
	{
		this.lastModifiedState.update(lastModified, true);
	}

	protected void syncLastModified()
	{
		this.lastModifiedState.updateNow(true);
	}

	protected void syncInternalState()
	{
		this.lastModifiedState.syncState(() ->
		{
			refreshInternalState();
		});
	}

	/**
	 * 刷新内部状态，通常是重新加载{@linkplain #getChartPluginMap()}，子类根据需要重写此方法。
	 */
	protected void refreshInternalState()
	{
	}
}
