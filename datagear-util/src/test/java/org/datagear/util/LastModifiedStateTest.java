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

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * {@linkplain LastModifiedState}单元测试类。
 * 
 * @author datagear@163.com
 *
 */
public class LastModifiedStateTest
{
	private LastModifiedService lastModifiedService = new SimpleLastModifiedService();

	@Test
	public void test() throws Exception
	{
		{
			LastModifiedState state = new LastModifiedState(lastModifiedService, "test");
			StateRunnable runnable = new StateRunnable();

			assertEquals(LastModifiedService.LAST_MODIFIED_UNSET, state.value());

			state.syncState(runnable);
			assertEquals(0, runnable.getCount());

			Thread.sleep(10);

			state.updateNow(true);
			state.syncState(runnable);
			assertEquals(0, runnable.getCount());

			Thread.sleep(10);

			state.updateNow(false);
			state.syncState(runnable);
			assertEquals(1, runnable.getCount());

			Thread.sleep(10);

			state.syncState(runnable);
			assertEquals(1, runnable.getCount());

			Thread.sleep(10);

			state.syncState(runnable);
			assertEquals(1, runnable.getCount());

			Thread.sleep(10);

			state.syncStateOr(true, runnable);
			assertEquals(2, runnable.getCount());

			Thread.sleep(10);

			state.syncStateOr(false, runnable);
			assertEquals(2, runnable.getCount());

			Thread.sleep(10);

			state.syncStateOr(true, runnable);
			assertEquals(3, runnable.getCount());

			Thread.sleep(10);

			state.syncState(runnable);
			assertEquals(3, runnable.getCount());
		}
	}

	protected static class StateRunnable implements Runnable
	{
		private int count = 0;

		public StateRunnable()
		{
			super();
		}

		public int getCount()
		{
			return count;
		}

		public void setCount(int count)
		{
			this.count = count;
		}

		@Override
		public void run()
		{
			this.count++;
		}
	}
}
