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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.datagear.analysis.ChartPlugin;
import org.datagear.analysis.ChartPluginResource;
import org.datagear.analysis.support.ZipEntryChartPluginResource;
import org.datagear.util.FileUtil;
import org.datagear.util.IOUtil;
import org.datagear.util.LastModifiedService;
import org.datagear.util.LastModifiedState;
import org.datagear.util.SimpleLastModifiedService;
import org.junit.Test;

/**
 * {@linkplain DirectoryHtmlChartPluginManager}单元测试类。
 * 
 * @author datagear@163.com
 *
 */
public class DirectoryHtmlChartPluginManagerTest
{
	public DirectoryHtmlChartPluginManagerTest()
	{
		super();
	}

	@Test
	public void uploadTest() throws Exception
	{
		File root = FileUtil.getFile("target/DirectoryHtmlChartPluginManagerTest/uploadTest/", true);
		File tmpDirectory = FileUtil.getFile("target/tmp/", true);
		File managerDirectory = FileUtil.getFile(root, "manager/", true);
		File uploadDirectory = FileUtil.getFile(root, "upload/", true);

		HtmlChartPluginLoader htmlChartPluginLoader = new HtmlChartPluginLoader();
		LastModifiedService lastModifiedService = new SimpleLastModifiedService();
		LastModifiedState lastModifiedState = new LastModifiedState(lastModifiedService,
				DirectoryHtmlChartPluginManager.class.getName());

		DirectoryHtmlChartPluginManager manager = new DirectoryHtmlChartPluginManager(
				managerDirectory, htmlChartPluginLoader, lastModifiedState);
		manager.setTmpDirectory(tmpDirectory);

		FileUtil.clearDirectory(managerDirectory);
		FileUtil.clearDirectory(uploadDirectory);

		try (InputStream in = DirectoryHtmlChartPluginManagerTest.class.getClassLoader().getResourceAsStream(
				"org/datagear/analysis/support/html/directoryHtmlChartPluginManagerTest/plugin.current.zip"))
		{
			IOUtil.write(in, FileUtil.getFile(managerDirectory, "plugin.zip"));
		}

		try (InputStream in = DirectoryHtmlChartPluginManagerTest.class.getClassLoader().getResourceAsStream(
				"org/datagear/analysis/support/html/directoryHtmlChartPluginManagerTest/plugin.upload.zip"))
		{
			IOUtil.write(in, FileUtil.getFile(uploadDirectory, "plugin.zip"));
		}

		manager.init();

		long lastModified1 = manager.getLastModified();
		long lastModified2 = manager.getLastModified();
		long lastModified3 = manager.getLastModified();

		ChartPlugin plugin = manager.get("test");

		assertNotNull(plugin);
		assertEquals("0.1.0", plugin.getVersion());
		assertEquals(lastModified2, lastModified1);
		assertEquals(lastModified3, lastModified1);

		{
			Set<HtmlChartPlugin> uploaded = manager.upload(uploadDirectory);
			plugin = manager.get("test");

			assertEquals(1, uploaded.size());
			assertNotNull(plugin);
			assertEquals("0.1.1", plugin.getVersion());

			List<ChartPluginResource> resources = plugin.getResources();
			assertEquals(1, resources.size());

			Collections.sort(resources, new Comparator<ChartPluginResource>()
			{
				@Override
				public int compare(ChartPluginResource o1, ChartPluginResource o2)
				{
					return o1.getName().compareTo(o2.getName());
				}
			});

			assertTrue(resources.get(0) instanceof ZipEntryChartPluginResource);
			assertEquals("plugin.json", resources.get(0).getName());
			assertEquals(FileUtil.getFile(managerDirectory, "plugin.zip"),
					((ZipEntryChartPluginResource) resources.get(0)).getZipFile());

			lastModified2 = manager.getLastModified();
			assertTrue(lastModified2 != lastModified1);
		}

		{
			Set<HtmlChartPlugin> uploaded = manager.upload(uploadDirectory);
			plugin = manager.get("test");

			assertEquals(0, uploaded.size());

			assertNotNull(plugin);
			assertEquals("0.1.1", plugin.getVersion());

			lastModified3 = manager.getLastModified();
			assertTrue(lastModified3 != lastModified1);
			assertTrue(lastModified3 == lastModified2);
		}
	}

	@Test
	public void refreshInternalStateTest() throws Exception
	{
		File root = FileUtil.getFile("target/DirectoryHtmlChartPluginManagerTest/refreshInternalStateTest/", true);
		File tmpDirectory = FileUtil.getFile("target/tmp/", true);
		File managerDirectory = FileUtil.getFile(root, "manager/", true);

		HtmlChartPluginLoader htmlChartPluginLoader = new HtmlChartPluginLoader();
		LastModifiedService lastModifiedService = new SimpleLastModifiedService();
		LastModifiedState lastModifiedState = new LastModifiedState(lastModifiedService,
				TestDirectoryHtmlChartPluginManager.class.getName());

		TestDirectoryHtmlChartPluginManager manager = new TestDirectoryHtmlChartPluginManager(managerDirectory,
				htmlChartPluginLoader, lastModifiedState);
		manager.setTmpDirectory(tmpDirectory);

		FileUtil.clearDirectory(managerDirectory);

		try (InputStream in = TestDirectoryHtmlChartPluginManager.class.getClassLoader().getResourceAsStream(
				"org/datagear/analysis/support/html/directoryHtmlChartPluginManagerTest/plugin.current.zip"))
		{
			IOUtil.write(in, FileUtil.getFile(managerDirectory, "plugin.zip"));
		}

		assertEquals(0, manager.getAll().size());
		assertEquals(0, manager.getSyncCount());

		{
			lastModifiedState.updateNow(true);

			assertEquals(0, manager.getAll().size());
			assertEquals(0, manager.getSyncCount());
		}

		{
			Thread.sleep(10);
			lastModifiedState.updateNow(false);

			assertEquals(1, manager.getAll().size());
			assertEquals(1, manager.getSyncCount());
		}

		{
			Thread.sleep(10);
			lastModifiedState.updateNow(false);

			ChartPlugin plugin = manager.get("test");
			manager.isRegisterable(plugin);

			assertEquals(2, manager.getSyncCount());
		}

		{
			Thread.sleep(10);
			lastModifiedState.updateNow(false);

			ChartPlugin plugin = manager.get("test");
			manager.register(plugin);

			assertEquals(3, manager.getSyncCount());
		}

		{
			Thread.sleep(10);
			lastModifiedState.updateNow(false);

			ChartPlugin plugin = manager.get("test");
			manager.remove(plugin.getId());
			manager.register(plugin);

			assertEquals(4, manager.getSyncCount());
		}

		{
			Thread.sleep(10);
			lastModifiedState.updateNow(false);

			manager.get("test");
			manager.get("test");
			manager.get("test");

			assertEquals(5, manager.getSyncCount());
		}

		{
			Thread.sleep(10);
			lastModifiedState.updateNow(false);

			manager.getAll(HtmlChartPlugin.class);
			manager.getAll(HtmlChartPlugin.class);
			manager.getAll(HtmlChartPlugin.class);

			assertEquals(6, manager.getSyncCount());
		}

		{
			Thread.sleep(10);
			lastModifiedState.updateNow(false);

			manager.getAll((Comparator<ChartPlugin>) null);
			manager.getAll((Comparator<ChartPlugin>) null);
			manager.getAll((Comparator<ChartPlugin>) null);

			assertEquals(7, manager.getSyncCount());
		}

		{
			Thread.sleep(10);
			lastModifiedState.updateNow(false);

			manager.upload(FileUtil.getFile(root, "upload/", true));
			manager.upload(FileUtil.getFile(root, "upload/", true));
			manager.upload(FileUtil.getFile(root, "upload/", true));

			assertEquals(8, manager.getSyncCount());
		}

		{
			Thread.sleep(10);
			lastModifiedState.updateNow(false);

			File downloadDir = FileUtil.getFile(root, "download/", true);
			try (OutputStream o1 = IOUtil.getOutputStream(FileUtil.getFile(downloadDir, "p1.zip"));
					OutputStream o2 = IOUtil.getOutputStream(FileUtil.getFile(downloadDir, "p2.zip"));
					OutputStream o3 = IOUtil.getOutputStream(FileUtil.getFile(downloadDir, "p3.zip")))
			{
				manager.download(o1, "test");
				manager.download(o2, "test");
				manager.download(o3, "test");
			}

			assertEquals(9, manager.getSyncCount());
		}
	}

	protected static class TestDirectoryHtmlChartPluginManager extends DirectoryHtmlChartPluginManager
	{
		private int syncCount = 0;

		public TestDirectoryHtmlChartPluginManager()
		{
			super();
		}

		public TestDirectoryHtmlChartPluginManager(File directory, HtmlChartPluginLoader htmlChartPluginLoader,
				LastModifiedState lastModifiedState)
		{
			super(directory, htmlChartPluginLoader, lastModifiedState);
		}

		public TestDirectoryHtmlChartPluginManager(String directory, HtmlChartPluginLoader htmlChartPluginLoader,
				LastModifiedState lastModifiedState)
		{
			super(directory, htmlChartPluginLoader, lastModifiedState);
		}

		public int getSyncCount()
		{
			return syncCount;
		}

		public void setSyncCount(int syncCount)
		{
			this.syncCount = syncCount;
		}

		@Override
		protected void refreshInternalState()
		{
			super.refreshInternalState();
			this.syncCount++;
		}
	}
}
