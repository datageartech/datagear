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

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * {@linkplain LoadEntityPolicy}单元测试。
 * 
 * @author datagear@163.com
 *
 */
public class LoadEntityPolicyTest
{
	@Test
	public void test()
	{
		{
			LoadEntityPolicy policy = new LoadEntityPolicy("all");

			assertTrue(policy.isPatternAll());
			assertFalse(policy.isPatternPermit());
			assertFalse(policy.isPatternNone());
			assertFalse(policy.isPatternList());
		}

		{
			LoadEntityPolicy policy = new LoadEntityPolicy("ALL");

			assertTrue(policy.isPatternAll());
			assertFalse(policy.isPatternPermit());
			assertFalse(policy.isPatternNone());
			assertFalse(policy.isPatternList());
		}

		{
			LoadEntityPolicy policy = new LoadEntityPolicy("permit");

			assertFalse(policy.isPatternAll());
			assertTrue(policy.isPatternPermit());
			assertFalse(policy.isPatternNone());
			assertFalse(policy.isPatternList());
		}

		{
			LoadEntityPolicy policy = new LoadEntityPolicy("PERMIT");

			assertFalse(policy.isPatternAll());
			assertTrue(policy.isPatternPermit());
			assertFalse(policy.isPatternNone());
			assertFalse(policy.isPatternList());
		}

		{
			LoadEntityPolicy policy = new LoadEntityPolicy("permitted");

			assertFalse(policy.isPatternAll());
			assertTrue(policy.isPatternPermit());
			assertFalse(policy.isPatternNone());
			assertFalse(policy.isPatternList());
		}

		{
			LoadEntityPolicy policy = new LoadEntityPolicy("PERMITTED");

			assertFalse(policy.isPatternAll());
			assertTrue(policy.isPatternPermit());
			assertFalse(policy.isPatternNone());
			assertFalse(policy.isPatternList());
		}

		{
			LoadEntityPolicy policy = new LoadEntityPolicy("none");

			assertFalse(policy.isPatternAll());
			assertFalse(policy.isPatternPermit());
			assertTrue(policy.isPatternNone());
			assertFalse(policy.isPatternList());
		}

		{
			LoadEntityPolicy policy = new LoadEntityPolicy("NONE");

			assertFalse(policy.isPatternAll());
			assertFalse(policy.isPatternPermit());
			assertTrue(policy.isPatternNone());
			assertFalse(policy.isPatternList());
		}

		{
			LoadEntityPolicy policy = new LoadEntityPolicy("aaa");

			assertFalse(policy.isPatternAll());
			assertFalse(policy.isPatternPermit());
			assertFalse(policy.isPatternNone());
			assertTrue(policy.isPatternList());
			assertTrue(policy.getEntityIds().size() == 1);
			assertTrue(policy.inList("aaa"));
			assertFalse(policy.inList("bbb"));
		}

		{
			LoadEntityPolicy policy = new LoadEntityPolicy("aaa, bbb");

			assertFalse(policy.isPatternAll());
			assertFalse(policy.isPatternPermit());
			assertFalse(policy.isPatternNone());
			assertTrue(policy.isPatternList());
			assertTrue(policy.getEntityIds().size() == 2);
			assertTrue(policy.inList("aaa"));
			assertTrue(policy.inList("bbb"));
			assertFalse(policy.inList("ccc"));
		}

		{
			LoadEntityPolicy policy = new LoadEntityPolicy(" aaa, bbb ");

			assertFalse(policy.isPatternAll());
			assertFalse(policy.isPatternPermit());
			assertFalse(policy.isPatternNone());
			assertTrue(policy.isPatternList());
			assertTrue(policy.getEntityIds().size() == 2);
			assertTrue(policy.inList("aaa"));
			assertTrue(policy.inList("bbb"));
			assertFalse(policy.inList("ccc"));
		}
	}
}
