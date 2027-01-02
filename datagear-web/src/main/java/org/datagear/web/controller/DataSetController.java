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

package org.datagear.web.controller;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.zip.ZipOutputStream;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.datagear.analysis.DataSet;
import org.datagear.analysis.DataSetField;
import org.datagear.analysis.DataSetParam;
import org.datagear.analysis.DataSetQuery;
import org.datagear.analysis.NameAwareUtil;
import org.datagear.analysis.ResolvedDataSetResult;
import org.datagear.analysis.support.AbstractResolvableResourceDataSet;
import org.datagear.analysis.support.ProfileDataSet;
import org.datagear.analysis.support.TemplateResolvedDataSetResult;
import org.datagear.analysis.support.datasettpl.DataSetFmkTemplateResolvers;
import org.datagear.analysis.support.datasettpl.TemplateContext;
import org.datagear.management.domain.AnalysisProjectAwareEntity;
import org.datagear.management.domain.CsvFileDataSetEntity;
import org.datagear.management.domain.CsvValueDataSetEntity;
import org.datagear.management.domain.DataSetEntity;
import org.datagear.management.domain.DirectoryFileDataSetEntity;
import org.datagear.management.domain.DtbsSource;
import org.datagear.management.domain.ExcelDataSetEntity;
import org.datagear.management.domain.FileSource;
import org.datagear.management.domain.HttpDataSetEntity;
import org.datagear.management.domain.JsonFileDataSetEntity;
import org.datagear.management.domain.JsonValueDataSetEntity;
import org.datagear.management.domain.SqlDataSetEntity;
import org.datagear.management.domain.User;
import org.datagear.management.service.AnalysisProjectService;
import org.datagear.management.service.DataSetEntityService;
import org.datagear.management.service.FileSourceService;
import org.datagear.management.util.DtbsSourceConnectionFactory;
import org.datagear.management.util.ManagementSupport;
import org.datagear.util.FileUtil;
import org.datagear.util.IDUtil;
import org.datagear.util.IOUtil;
import org.datagear.util.StringUtil;
import org.datagear.util.dirquery.DirectoryPagingQuery;
import org.datagear.util.dirquery.DirectoryQuerySupport;
import org.datagear.util.dirquery.ResultFileInfo;
import org.datagear.util.function.OnceSupplier;
import org.datagear.util.query.PagingData;
import org.datagear.web.analysis.WebDashboardQueryConverter;
import org.datagear.web.util.AnalysisProjectAwareSupport;
import org.datagear.web.util.OperationMessage;
import org.datagear.web.vo.APIDDataFilterPagingQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

/**
 * 数据集控制器。
 * 
 * @author datagear@163.com
 *
 */
@Controller
@RequestMapping("/dataSet")
public class DataSetController extends AbstractDtbsSourceConnController
{
	@Autowired
	private DataSetEntityService dataSetEntityService;

	@Autowired
	private AnalysisProjectService analysisProjectService;

	@Autowired
	private File tempDirectory;

	@Autowired
	private WebDashboardQueryConverter webDashboardQueryConverter;

	@Autowired
	private FileSourceService fileSourceService;

	@Autowired
	private ManagementSupport managementSupport;

	@Autowired
	private AnalysisProjectAwareSupport analysisProjectAwareSupport;

	public DataSetController()
	{
		super();
	}

	public DataSetEntityService getDataSetEntityService()
	{
		return dataSetEntityService;
	}

	public void setDataSetEntityService(DataSetEntityService dataSetEntityService)
	{
		this.dataSetEntityService = dataSetEntityService;
	}

	public AnalysisProjectService getAnalysisProjectService()
	{
		return analysisProjectService;
	}

	public void setAnalysisProjectService(AnalysisProjectService analysisProjectService)
	{
		this.analysisProjectService = analysisProjectService;
	}

	public File getTempDirectory()
	{
		return tempDirectory;
	}

	public void setTempDirectory(File tempDirectory)
	{
		this.tempDirectory = tempDirectory;
	}

	public WebDashboardQueryConverter getWebDashboardQueryConverter()
	{
		return webDashboardQueryConverter;
	}

	public void setWebDashboardQueryConverter(WebDashboardQueryConverter webDashboardQueryConverter)
	{
		this.webDashboardQueryConverter = webDashboardQueryConverter;
	}

	public FileSourceService getFileSourceService()
	{
		return fileSourceService;
	}

	public void setFileSourceService(FileSourceService fileSourceService)
	{
		this.fileSourceService = fileSourceService;
	}

	public ManagementSupport getManagementSupport()
	{
		return managementSupport;
	}

	public void setManagementSupport(ManagementSupport managementSupport)
	{
		this.managementSupport = managementSupport;
	}

	public AnalysisProjectAwareSupport getAnalysisProjectAwareSupport()
	{
		return analysisProjectAwareSupport;
	}

	public void setAnalysisProjectAwareSupport(AnalysisProjectAwareSupport analysisProjectAwareSupport)
	{
		this.analysisProjectAwareSupport = analysisProjectAwareSupport;
	}

	@RequestMapping("/add/" + DataSetEntity.DATA_SET_TYPE_SQL)
	public String addSql(HttpServletRequest request, HttpServletResponse response,
			Model model)
	{
		setFormAction(model, REQUEST_ACTION_ADD, "saveAdd/" + DataSetEntity.DATA_SET_TYPE_SQL);

		SqlDataSetEntity entity = createAddSql(request, model);
		setRequestAnalysisProject(request, entity);
		toFormResponseData(request, entity);
		setFormPageAttr(request, model, entity);

		return buildFormView(entity.getDataSetType());
	}

	protected SqlDataSetEntity createAddSql(HttpServletRequest request, Model model)
	{
		return new SqlDataSetEntity();
	}

	@RequestMapping(value = "/saveAdd/" + DataSetEntity.DATA_SET_TYPE_SQL, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveAddSql(HttpServletRequest request, HttpServletResponse response,
			@RequestBody SqlDataSetEntity entity)
	{
		User user = getCurrentUser();

		inflateSaveAddBaseInfo(request, user, entity);
		inflateSaveEntity(request, entity);
		trimSqlDataSetEntity(entity);
		checkSaveSqlDataSetEntity(request, user, entity, null);
		this.dataSetEntityService.add(user, entity);

		toFormResponseData(request, entity);

		return optSuccessDataResponseEntity(request, entity);
	}

	@RequestMapping("/add/" + DataSetEntity.DATA_SET_TYPE_JsonValue)
	public String addJsonValue(HttpServletRequest request, HttpServletResponse response,
			Model model)
	{
		setFormAction(model, REQUEST_ACTION_ADD, "saveAdd/" + DataSetEntity.DATA_SET_TYPE_JsonValue);

		JsonValueDataSetEntity entity = createAddJsonValue(request, model);
		setRequestAnalysisProject(request, entity);
		toFormResponseData(request, entity);
		setFormPageAttr(request, model, entity);

		return buildFormView(entity.getDataSetType());
	}

	protected JsonValueDataSetEntity createAddJsonValue(HttpServletRequest request, Model model)
	{
		return new JsonValueDataSetEntity();
	}

	@RequestMapping(value = "/saveAdd/" + DataSetEntity.DATA_SET_TYPE_JsonValue, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveAddJsonValue(HttpServletRequest request,
			HttpServletResponse response, @RequestBody JsonValueDataSetEntity entity)
	{
		User user = getCurrentUser();

		inflateSaveAddBaseInfo(request, user, entity);
		inflateSaveEntity(request, entity);
		checkSaveJsonValueDataSetEntity(request, user, entity, null);
		this.dataSetEntityService.add(user, entity);

		toFormResponseData(request, entity);

		return optSuccessDataResponseEntity(request, entity);
	}

	@RequestMapping("/add/" + DataSetEntity.DATA_SET_TYPE_JsonFile)
	public String addJsonFile(HttpServletRequest request, HttpServletResponse response,
			Model model)
	{
		setFormAction(model, REQUEST_ACTION_ADD, "saveAdd/" + DataSetEntity.DATA_SET_TYPE_JsonFile);

		JsonFileDataSetEntity entity = createAddJsonFile(request, model);
		setRequestAnalysisProject(request, entity);
		toFormResponseData(request, entity);
		setFormPageAttr(request, model, entity);
		setFormPageTmpWorkDirName(request, model, entity);

		return buildFormView(entity.getDataSetType());
	}

	protected JsonFileDataSetEntity createAddJsonFile(HttpServletRequest request, Model model)
	{
		JsonFileDataSetEntity entity = new JsonFileDataSetEntity();
		entity.setFileSourceType(DirectoryFileDataSetEntity.FILE_SOURCE_TYPE_UPLOAD);

		return entity;
	}

	@RequestMapping(value = "/saveAdd/" + DataSetEntity.DATA_SET_TYPE_JsonFile, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveAddJsonFile(HttpServletRequest request, HttpServletResponse response,
			@RequestBody JsonFileDataSetEntity entity, @RequestParam("tmpWorkDirName") String tmpWorkDirName)
			throws Throwable
	{
		User user = getCurrentUser();

		inflateSaveAddBaseInfo(request, user, entity);
		inflateSaveEntity(request, entity);
		checkSaveJsonFileDataSetEntity(request, user, entity, null);
		this.dataSetEntityService.add(user, entity);
		moveToDirectoryFileDataSetEntityDir(entity, tmpWorkDirName);

		toFormResponseData(request, entity);
		
		return optSuccessDataResponseEntity(request, entity);
	}

	@RequestMapping("/add/" + DataSetEntity.DATA_SET_TYPE_Excel)
	public String addExcel(HttpServletRequest request, HttpServletResponse response,
			Model model)
	{
		setFormAction(model, REQUEST_ACTION_ADD, "saveAdd/" + DataSetEntity.DATA_SET_TYPE_Excel);

		ExcelDataSetEntity entity = createAddExcel(request, model);
		setRequestAnalysisProject(request, entity);
		toFormResponseData(request, entity);
		setFormPageAttr(request, model, entity);
		setFormPageTmpWorkDirName(request, model, entity);

		return buildFormView(entity.getDataSetType());
	}

	protected ExcelDataSetEntity createAddExcel(HttpServletRequest request, Model model)
	{
		ExcelDataSetEntity entity = new ExcelDataSetEntity();
		entity.setFileSourceType(DirectoryFileDataSetEntity.FILE_SOURCE_TYPE_UPLOAD);
		entity.setNameRow(1);

		return entity;
	}

	@RequestMapping(value = "/saveAdd/" + DataSetEntity.DATA_SET_TYPE_Excel, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveAddExcel(HttpServletRequest request, HttpServletResponse response,
			@RequestBody ExcelDataSetEntity entity, @RequestParam("tmpWorkDirName") String tmpWorkDirName)
			throws Throwable
	{
		User user = getCurrentUser();

		inflateSaveAddBaseInfo(request, user, entity);
		inflateSaveEntity(request, entity);
		checkSaveExcelDataSetEntity(request, user, entity, null);
		this.dataSetEntityService.add(user, entity);
		moveToDirectoryFileDataSetEntityDir(entity, tmpWorkDirName);

		toFormResponseData(request, entity);

		return optSuccessDataResponseEntity(request, entity);
	}

	@RequestMapping("/add/" + DataSetEntity.DATA_SET_TYPE_CsvValue)
	public String addCsvValue(HttpServletRequest request, HttpServletResponse response,
			Model model)
	{
		setFormAction(model, REQUEST_ACTION_ADD, "saveAdd/" + DataSetEntity.DATA_SET_TYPE_CsvValue);

		CsvValueDataSetEntity entity = createAddCsvValue(request, model);
		setRequestAnalysisProject(request, entity);
		toFormResponseData(request, entity);
		setFormPageAttr(request, model, entity);

		return buildFormView(entity.getDataSetType());
	}

	protected CsvValueDataSetEntity createAddCsvValue(HttpServletRequest request, Model model)
	{
		CsvValueDataSetEntity entity = new CsvValueDataSetEntity();
		entity.setNameRow(1);

		return entity;
	}

	@RequestMapping(value = "/saveAdd/" + DataSetEntity.DATA_SET_TYPE_CsvValue, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveAddCsvValue(HttpServletRequest request, HttpServletResponse response,
			@RequestBody CsvValueDataSetEntity entity)
	{
		User user = getCurrentUser();

		inflateSaveAddBaseInfo(request, user, entity);
		inflateSaveEntity(request, entity);
		checkSaveCsvValueDataSetEntity(request, user, entity, null);
		this.dataSetEntityService.add(user, entity);

		toFormResponseData(request, entity);

		return optSuccessDataResponseEntity(request, entity);
	}

	@RequestMapping("/add/" + DataSetEntity.DATA_SET_TYPE_CsvFile)
	public String addCsvFile(HttpServletRequest request, HttpServletResponse response,
			Model model)
	{
		setFormAction(model, REQUEST_ACTION_ADD, "saveAdd/" + DataSetEntity.DATA_SET_TYPE_CsvFile);

		CsvFileDataSetEntity entity = createAddCsvFile(request, model);
		setRequestAnalysisProject(request, entity);
		toFormResponseData(request, entity);
		setFormPageAttr(request, model, entity);
		setFormPageTmpWorkDirName(request, model, entity);

		return buildFormView(entity.getDataSetType());
	}

	protected CsvFileDataSetEntity createAddCsvFile(HttpServletRequest request, Model model)
	{
		CsvFileDataSetEntity entity = new CsvFileDataSetEntity();
		entity.setFileSourceType(DirectoryFileDataSetEntity.FILE_SOURCE_TYPE_UPLOAD);
		entity.setNameRow(1);

		return entity;
	}

	@RequestMapping(value = "/saveAdd/" + DataSetEntity.DATA_SET_TYPE_CsvFile, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveAddCsvFile(HttpServletRequest request, HttpServletResponse response,
			@RequestBody CsvFileDataSetEntity entity, @RequestParam("tmpWorkDirName") String tmpWorkDirName)
			throws Throwable
	{
		User user = getCurrentUser();

		inflateSaveAddBaseInfo(request, user, entity);
		inflateSaveEntity(request, entity);
		checkSaveCsvFileDataSetEntity(request, user, entity, null);
		this.dataSetEntityService.add(user, entity);
		moveToDirectoryFileDataSetEntityDir(entity, tmpWorkDirName);

		toFormResponseData(request, entity);
		
		return optSuccessDataResponseEntity(request, entity);
	}

	@RequestMapping("/add/" + DataSetEntity.DATA_SET_TYPE_Http)
	public String addHttp(HttpServletRequest request, HttpServletResponse response,
			Model model)
	{
		setFormAction(model, REQUEST_ACTION_ADD, "saveAdd/" + DataSetEntity.DATA_SET_TYPE_Http);

		HttpDataSetEntity entity = createAddHttp(request, model);
		setRequestAnalysisProject(request, entity);
		toFormResponseData(request, entity);
		setFormPageAttr(request, model, entity);

		return buildFormView(entity.getDataSetType());
	}

	protected HttpDataSetEntity createAddHttp(HttpServletRequest request, Model model)
	{
		HttpDataSetEntity entity = new HttpDataSetEntity();
		entity.setEncodeUri(true);

		return entity;
	}

	@RequestMapping(value = "/saveAdd/" + DataSetEntity.DATA_SET_TYPE_Http, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveAddHttp(HttpServletRequest request, HttpServletResponse response,
			@RequestBody HttpDataSetEntity entity)
	{
		User user = getCurrentUser();

		inflateSaveAddBaseInfo(request, user, entity);
		inflateSaveEntity(request, entity);
		checkSaveHttpDataSetEntity(request, user, entity, null);
		this.dataSetEntityService.add(user, entity);

		toFormResponseData(request, entity);
		
		return optSuccessDataResponseEntity(request, entity);
	}

	protected void inflateSaveAddBaseInfo(HttpServletRequest request, User user, DataSetEntity entity)
	{
		entity.setId(IDUtil.randomIdOnTime20());
		inflateCreateUserAndTime(entity, user);
	}

	@RequestMapping("/copy")
	public String copy(HttpServletRequest request, HttpServletResponse response, Model model,
			@RequestParam("id") String id) throws Throwable
	{
		User user = getCurrentUser();

		// 敏感信息较多，至少有编辑权限才允许复制
		DataSetEntity entity = getByIdForEdit(this.dataSetEntityService, user, id);
		setFormAction(model, REQUEST_ACTION_COPY, "saveAdd/" + entity.getDataSetType());

		toCopyResponseData(request, model, user, entity);
		setFormPageAttr(request, model, entity);

		return buildFormView(entity.getDataSetType());
	}

	protected void toCopyResponseData(HttpServletRequest request, Model model, User user, DataSetEntity entity)
			throws Throwable
	{
		if (entity instanceof SqlDataSetEntity)
		{
			SqlDataSetEntity dataSetEntity = (SqlDataSetEntity) entity;

			this.managementSupport.setRefNullIfDenied(user, dataSetEntity, (t) ->
			{
				DtbsSourceConnectionFactory connectionFactory = t.getConnectionFactory();
				return (connectionFactory == null ? null : connectionFactory.getDtbsSource());

			}, (t) ->
			{
				t.setConnectionFactory(null);

			}, getDtbsSourceService());
		}
		else if (entity instanceof DirectoryFileDataSetEntity)
		{
			DirectoryFileDataSetEntity dataSetEntity = (DirectoryFileDataSetEntity) entity;

			this.managementSupport.setRefNullIfDenied(user, dataSetEntity, (t) ->
			{
				return t.getFileSource();

			}, (t) ->
			{
				t.setFileSource(null);
				t.setFileSourceFileName(null);

			}, getFileSourceService());

			// 清空上传文件信息
			dataSetEntity.setDirectory(null);
			dataSetEntity.setFileName(null);
			dataSetEntity.setDisplayName(null);
		}

		this.analysisProjectAwareSupport.setRefNullIfDenied(user, entity, getAnalysisProjectService());
		toFormResponseData(request, entity);
		entity.setId(null);
	}

	@RequestMapping("/edit/{id}")
	public String edit(HttpServletRequest request, HttpServletResponse response, Model model,
			@PathVariable("id") String id) throws Throwable
	{
		User user = getCurrentUser();

		DataSetEntity entity = getByIdForEdit(this.dataSetEntityService, user, id);
		setFormAction(model, REQUEST_ACTION_EDIT, "saveEdit/" + entity.getDataSetType());

		toFormResponseData(request, entity);
		setFormPageAttr(request, model, entity);

		return buildFormView(entity.getDataSetType());
	}

	@RequestMapping(value = "/saveEdit/" + DataSetEntity.DATA_SET_TYPE_SQL, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveEditSql(HttpServletRequest request, HttpServletResponse response,
			@RequestBody SqlDataSetEntity entity)
	{
		User user = getCurrentUser();

		inflateSaveEntity(request, entity);
		trimSqlDataSetEntity(entity);

		checkSaveSqlDataSetEntity(request, user, entity,
				new OnceSupplier<>(() ->
				{
					return (SqlDataSetEntity) getByIdForEdit(getDataSetEntityService(), user, entity.getId());
				}));

		this.dataSetEntityService.update(user, entity);
		
		toFormResponseData(request, entity);

		return optSuccessDataResponseEntity(request, entity);
	}

	@RequestMapping(value = "/saveEdit/" + DataSetEntity.DATA_SET_TYPE_JsonValue, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveEditJsonValue(HttpServletRequest request,
			HttpServletResponse response, @RequestBody JsonValueDataSetEntity entity)
	{
		User user = getCurrentUser();

		inflateSaveEntity(request, entity);
		checkSaveJsonValueDataSetEntity(request, user, entity,
				new OnceSupplier<>(() ->
				{
					return (JsonValueDataSetEntity) getByIdForEdit(getDataSetEntityService(), user, entity.getId());
				}));
		this.dataSetEntityService.update(user, entity);

		toFormResponseData(request, entity);
		
		return optSuccessDataResponseEntity(request, entity);
	}

	@RequestMapping(value = "/saveEdit/" + DataSetEntity.DATA_SET_TYPE_JsonFile, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveEditJsonFile(HttpServletRequest request,
			HttpServletResponse response, @RequestBody JsonFileDataSetEntity entity) throws Throwable
	{
		User user = getCurrentUser();

		inflateSaveEntity(request, entity);
		checkSaveJsonFileDataSetEntity(request, user, entity,
				new OnceSupplier<>(() ->
				{
					return (JsonFileDataSetEntity) getByIdForEdit(getDataSetEntityService(), user, entity.getId());
				}));
		this.dataSetEntityService.update(user, entity);

		toFormResponseData(request, entity);
		
		return optSuccessDataResponseEntity(request, entity);
	}

	@RequestMapping(value = "/saveEdit/" + DataSetEntity.DATA_SET_TYPE_Excel, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveEditExcel(HttpServletRequest request, HttpServletResponse response,
			@RequestBody ExcelDataSetEntity entity)
			throws Throwable
	{
		User user = getCurrentUser();

		inflateSaveEntity(request, entity);
		checkSaveExcelDataSetEntity(request, user, entity,
				new OnceSupplier<>(() ->
				{
					return (ExcelDataSetEntity) getByIdForEdit(getDataSetEntityService(), user, entity.getId());
				}));
		this.dataSetEntityService.update(user, entity);

		toFormResponseData(request, entity);
		
		return optSuccessDataResponseEntity(request, entity);
	}

	@RequestMapping(value = "/saveEdit/" + DataSetEntity.DATA_SET_TYPE_CsvValue, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveEditCsvValue(HttpServletRequest request,
			HttpServletResponse response, @RequestBody CsvValueDataSetEntity entity)
	{
		User user = getCurrentUser();

		inflateSaveEntity(request, entity);
		checkSaveCsvValueDataSetEntity(request, user, entity,
				new OnceSupplier<>(() ->
				{
					return (CsvValueDataSetEntity) getByIdForEdit(getDataSetEntityService(), user, entity.getId());
				}));
		this.dataSetEntityService.update(user, entity);

		toFormResponseData(request, entity);
		
		return optSuccessDataResponseEntity(request, entity);
	}

	@RequestMapping(value = "/saveEdit/" + DataSetEntity.DATA_SET_TYPE_CsvFile, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveEditCsvFile(HttpServletRequest request, HttpServletResponse response,
			@RequestBody CsvFileDataSetEntity entity)
			throws Throwable
	{
		User user = getCurrentUser();

		inflateSaveEntity(request, entity);
		checkSaveCsvFileDataSetEntity(request, user, entity,
				new OnceSupplier<>(() ->
				{
					return (CsvFileDataSetEntity) getByIdForEdit(getDataSetEntityService(), user, entity.getId());
				}));
		this.dataSetEntityService.update(user, entity);

		toFormResponseData(request, entity);
		
		return optSuccessDataResponseEntity(request, entity);
	}

	@RequestMapping(value = "/saveEdit/" + DataSetEntity.DATA_SET_TYPE_Http, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveEditHttp(HttpServletRequest request, HttpServletResponse response,
			@RequestBody HttpDataSetEntity entity)
	{
		User user = getCurrentUser();

		inflateSaveEntity(request, entity);
		checkSaveHttpDataSetEntity(request, user, entity,
				new OnceSupplier<>(() ->
				{
					return (HttpDataSetEntity) getByIdForEdit(getDataSetEntityService(), user, entity.getId());
				}));
		this.dataSetEntityService.update(user, entity);

		toFormResponseData(request, entity);
		
		return optSuccessDataResponseEntity(request, entity);
	}

	@RequestMapping("/view/{id}")
	public String view(HttpServletRequest request, HttpServletResponse response, Model model,
			@PathVariable("id") String id) throws Throwable
	{
		User user = getCurrentUser();
		setFormAction(model, REQUEST_ACTION_VIEW, SUBMIT_ACTION_NONE);

		DataSetEntity entity = getByIdForView(this.dataSetEntityService, user, id);
		toFormResponseData(request, entity);
		setFormPageAttr(request, model, entity);

		return buildFormView(entity.getDataSetType());
	}

	@RequestMapping(value = "/getProfileDataSetByIds", produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public List<ProfileDataSet> getProfileDataSetByIds(HttpServletRequest request, HttpServletResponse response,
			Model model, @RequestParam("id") String[] ids)
	{
		List<ProfileDataSet> dataSets = new ArrayList<>();

		if (!isEmpty(ids))
		{
			User user = getCurrentUser();

			for (String id : ids)
			{
				ProfileDataSet dataSet = this.dataSetEntityService.getProfileDataSet(user, id);

				if (dataSet == null)
					throw new RecordNotFoundException();

				dataSets.add(dataSet);
			}
		}

		return dataSets;
	}

	@RequestMapping(value = "/delete", produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> delete(HttpServletRequest request, HttpServletResponse response,
			@RequestBody String[] ids) throws Throwable
	{
		User user = getCurrentUser();

		for (int i = 0; i < ids.length; i++)
		{
			String id = ids[i];
			this.dataSetEntityService.deleteById(user, id);
			handleForDelete(request, response, id);
		}

		return optSuccessResponseEntity(request);
	}

	protected void handleForDelete(HttpServletRequest request, HttpServletResponse response, String id) throws Throwable
	{
		File dataSetDirectory = getDataSetEntityService().getDataSetDirectory(id);
		FileUtil.deleteFile(dataSetDirectory);
	}

	@RequestMapping("/manage")
	public String manage(HttpServletRequest request, HttpServletResponse response,
			Model model)
	{
		model.addAttribute(KEY_REQUEST_ACTION, REQUEST_ACTION_MANAGE);
		setReadonlyAction(model);
		addAttributeForWriteJson(model, KEY_CURRENT_ANALYSIS_PROJECT,
				getRequestAnalysisProject(request, getAnalysisProjectService()));
		
		return "/dataSet/dataSet_table";
	}

	@RequestMapping(value = "/select")
	public String select(HttpServletRequest request, HttpServletResponse response, Model model)
	{
		setSelectAction(request, model);
		addAttributeForWriteJson(model, KEY_CURRENT_ANALYSIS_PROJECT,
				getRequestAnalysisProject(request, getAnalysisProjectService()));
		
		return "/dataSet/dataSet_table";
	}

	@RequestMapping(value = "/pagingQueryData", produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public PagingData<DataSetEntity> pagingQueryData(HttpServletRequest request, HttpServletResponse response,
			final Model springModel,
			@RequestBody(required = false) APIDDataFilterPagingQuery pagingQuery) throws Exception
	{
		pagingQuery = (pagingQuery == null ? new APIDDataFilterPagingQuery() : pagingQuery);
		User user = getCurrentUser();

		PagingData<DataSetEntity> pagingData = this.dataSetEntityService.pagingQuery(user, pagingQuery,
				pagingQuery.getDataFilter(), pagingQuery.getAnalysisProjectId());
		toQueryResponseData(request, pagingData.getItems());

		return pagingData;
	}

	@RequestMapping(value = "/file/{id}/uploadToWorkDir", produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public Map<String, Object> fileUploadToWorkDir(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("file") MultipartFile multipartFile, @PathVariable("id") String id,
			@RequestParam(value = "tmpWorkDir", required = false) Boolean tmpWorkDir,
			@RequestParam(value = "fileName", required = false) String fileName) throws Exception
	{
		User user = getCurrentUser();
		File directory = getDataSetFileDirForManage(request, user, id, tmpWorkDir, true);
		fileName = (StringUtil.isEmpty(fileName) ? multipartFile.getOriginalFilename() : fileName);
		File tmpFile = FileUtil.getFile(directory, fileName);
		multipartFile.transferTo(tmpFile);

		Map<String, Object> results = new HashMap<>();
		results.put("fileName", fileName);

		return results;
	}

	@RequestMapping(value = "/file/{id}/manage", produces = CONTENT_TYPE_JSON)
	public String fileManage(HttpServletRequest request, HttpServletResponse response, Model model,
			@PathVariable("id") String id, @RequestParam(value = "tmpWorkDir", required = false) Boolean tmpWorkDir)
			throws Exception
	{
		User user = getCurrentUser();
		getDataSetFileDirForManage(request, user, id, tmpWorkDir, false);
		setDataSetFilePageAttr(request, model, id, tmpWorkDir);

		return "/dataSet/file/dataSet_file_table";
	}

	@RequestMapping(value = "/file/{id}/select", produces = CONTENT_TYPE_JSON)
	public String fileSelect(HttpServletRequest request, HttpServletResponse response, Model model,
			@PathVariable("id") String id, @RequestParam(value = "tmpWorkDir", required = false) Boolean tmpWorkDir)
			throws Exception
	{
		String re = fileManage(request, response, model, id, tmpWorkDir);
		setSelectAction(request, model);
		return re;
	}

	@RequestMapping(value = "/file/{id}/pagingQueryData", produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public PagingData<ResultFileInfo> filePagingQueryData(HttpServletRequest request, HttpServletResponse response,
			@PathVariable("id") String id, @RequestParam(value = "tmpWorkDir", required = false) Boolean tmpWorkDir,
			@RequestBody(required = false) DirectoryPagingQuery pagingQuery) throws Exception
	{
		User user = getCurrentUser();
		File directory = getDataSetFileDirForManage(request, user, id, tmpWorkDir, false);
		pagingQuery = (pagingQuery == null ? new DirectoryPagingQuery() : pagingQuery);
		DirectoryQuerySupport qs = getDataSetDirQuerySupport(directory);

		return qs.pagingQuery(pagingQuery);
	}

	@RequestMapping(value = "/file/{id}/upload", produces = CONTENT_TYPE_JSON)
	public String fileUpload(HttpServletRequest request, HttpServletResponse response, Model model,
			@PathVariable("id") String id, @RequestParam(value = "tmpWorkDir", required = false) Boolean tmpWorkDir,
			@RequestParam(value = "saveDir", required = false) String saveDir)
			throws Exception
	{
		User user = getCurrentUser();
		getDataSetFileDirForManage(request, user, id, tmpWorkDir, false);

		setDataSetFilePageAttr(request, model, id, tmpWorkDir);
		setFormAction(model, REQUEST_ACTION_EDIT, "saveUpload");
		model.addAttribute("saveDir", FileUtil.toDisplayPath(saveDir, true));

		return "/dataSet/file/dataSet_file_upload";
	}

	@RequestMapping(value = "/file/uploadFile", produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public Map<String, Object> uploadFile(HttpServletRequest request, HttpServletResponse response,
			@RequestParam("file") MultipartFile multipartFile) throws Exception
	{
		File tmpDirectory = getTempDirectory();
		String fileName = multipartFile.getOriginalFilename();
		File file = FileUtil.generateUniqueFile(tmpDirectory);
		multipartFile.transferTo(file);

		String uploadFilePath = FileUtil.getRelativePath(tmpDirectory, file);

		Map<String, Object> results = new HashMap<>();
		results.put("filePath", uploadFilePath);
		results.put("fileName", fileName);

		return results;
	}

	@RequestMapping(value = "/file/{id}/saveUpload", produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> fileSaveUpload(HttpServletRequest request, HttpServletResponse response,
			@PathVariable("id") String id, @RequestParam(value = "tmpWorkDir", required = false) Boolean tmpWorkDir,
			@RequestBody FileSaveForm form) throws Exception
	{
		if (isEmpty(form.getFilePath()) || isEmpty(form.getSavePath()))
			throw new IllegalInputException();

		User user = getCurrentUser();
		File directory = getDataSetFileDirForManage(request, user, id, tmpWorkDir, true);
		File tmpDirectory = getTempDirectory();
		File file = FileUtil.getFile(tmpDirectory, form.getFilePath());
		File saveFile = FileUtil.getFile(directory, form.getSavePath());
		FileUtil.move(file, saveFile);

		return optSuccessResponseEntity(request);
	}

	@RequestMapping("/file/{id}/rename")
	public String fileRename(HttpServletRequest request, Model model, @PathVariable("id") String id,
			@RequestParam(value = "tmpWorkDir", required = false) Boolean tmpWorkDir, @RequestParam("path") String path)
			throws Exception
	{
		User user = getCurrentUser();
		File directory = getDataSetFileDirForManage(request, user, id, tmpWorkDir, false);
		File file = FileUtil.getFile(directory, path, false);
		FileRenameForm form = new FileRenameForm(path, file.getName());

		setDataSetFilePageAttr(request, model, id, tmpWorkDir);
		setFormAction(model, REQUEST_ACTION_EDIT, "saveRename");
		setFormModel(model, form);

		return "/dataSet/file/dataSet_file_rename";
	}

	@RequestMapping(value = "/file/{id}/saveRename", produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> fileSaveRename(HttpServletRequest request, Model model,
			@PathVariable("id") String id, @RequestParam(value = "tmpWorkDir", required = false) Boolean tmpWorkDir,
			@RequestBody FileRenameForm form) throws Exception
	{
		if (isEmpty(form.getPath()) || isEmpty(form.getName()) || FileUtil.hasPathSeparator(form.getName()))
			throw new IllegalInputException();

		User user = getCurrentUser();
		File directory = getDataSetFileDirForManage(request, user, id, tmpWorkDir, false);
		File file = FileUtil.getFile(directory, form.getPath(), false);

		// 文件不存在忽略即可
		if (!file.exists())
			return optSuccessResponseEntity(request);

		if (FileUtil.getSibling(file, form.getName()).exists())
		{
			return optFailResponseEntity(request, "file.error.targetFileExists");
		}
		else
		{
			FileUtil.rename(file, form.getName());
		}

		return optSuccessResponseEntity(request);
	}

	@RequestMapping("/file/{id}/move")
	public String fileMove(HttpServletRequest request, Model model, @PathVariable("id") String id,
			@RequestParam(value = "tmpWorkDir", required = false) Boolean tmpWorkDir, @RequestParam("path") String path)
			throws Exception
	{
		User user = getCurrentUser();
		File directory = getDataSetFileDirForManage(request, user, id, tmpWorkDir, false);
		File file = FileUtil.getFile(directory, path, false);

		String targetDir = path;
		if (file.exists() && !file.isDirectory())
		{
			File parent = file.getParentFile();
			targetDir = FileUtil.getRelativePath(directory, parent);
		}

		targetDir = FileUtil.toDisplayPath(targetDir, true, true);
		FileMoveForm form = new FileMoveForm(path, targetDir);

		setDataSetFilePageAttr(request, model, id, tmpWorkDir);
		setFormAction(model, REQUEST_ACTION_EDIT, "saveMove");
		setFormModel(model, form);

		return "/dataSet/file/dataSet_file_move";
	}

	@RequestMapping(value = "/file/{id}/saveMove", produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> saveMove(HttpServletRequest request, Model model,
			@PathVariable("id") String id, @RequestParam(value = "tmpWorkDir", required = false) Boolean tmpWorkDir,
			@RequestBody FileMoveForm form) throws Exception
	{
		if (isEmpty(form.getPath()) || isEmpty(form.getDirectory()))
			throw new IllegalInputException();

		User user = getCurrentUser();
		File directory = getDataSetFileDirForManage(request, user, id, tmpWorkDir, false);
		File file = FileUtil.getFile(directory, form.getPath(), false);

		// 文件不存在忽略即可
		if (!file.exists())
			return optSuccessResponseEntity(request);

		if (FileUtil.toDisplayPath(form.getDirectory(), true, true)
				.startsWith(FileUtil.toDisplayPath(form.getPath(), file.isDirectory())))
		{
			return optFailResponseEntity(request, "file.error.moveToSubDirNotAllowed");
		}

		File targetDirectory = FileUtil.getFile(directory, form.getDirectory(), false);

		if (!targetDirectory.exists())
			targetDirectory = FileUtil.getDirectory(directory, form.getDirectory(), true);

		if (!targetDirectory.isDirectory())
		{
			return optFailResponseEntity(request, "file.error.tagetFileNotDir");
		}

		if (FileUtil.getFile(targetDirectory, file.getName()).exists())
		{
			return optFailResponseEntity(request, "file.error.fileExistsInTargetDir");
		}

		FileUtil.moveToDir(file, targetDirectory);

		return optSuccessResponseEntity(request);
	}

	@RequestMapping(value = "/file/{id}/download")
	public void fileDownload(HttpServletRequest request, HttpServletResponse response, @PathVariable("id") String id,
			@RequestParam(value = "tmpWorkDir", required = false) Boolean tmpWorkDir, @RequestParam("path") String path)
			throws Exception
	{
		User user = getCurrentUser();
		File directory = getDataSetFileDirForManage(request, user, id, tmpWorkDir, false);
		File file = FileUtil.getFile(directory, path);

		if (!file.exists())
			throw new FileNotFoundException();

		String responseFileName = file.getName();

		if (file.isDirectory())
		{
			if (!FileUtil.isExtension(responseFileName, "zip"))
				responseFileName += ".zip";
		}

		response.setCharacterEncoding(IOUtil.CHARSET_UTF_8);
		setDownloadResponseHeader(request, response, responseFileName);
		OutputStream out = response.getOutputStream();

		if (file.isDirectory())
		{
			ZipOutputStream zout = null;

			try
			{
				zout = IOUtil.getZipOutputStream(out);
				IOUtil.writeFileToZipOutputStream(zout, file, file.getName());
			}
			finally
			{
				IOUtil.flush(zout);
				IOUtil.close(zout);
			}
		}
		else
		{
			IOUtil.write(file, out);
		}
	}

	@RequestMapping(value = "/file/{id}/delete", produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResponseEntity<OperationMessage> fileDelete(HttpServletRequest request, HttpServletResponse response,
			@PathVariable("id") String id, @RequestBody String[] paths,
			@RequestParam(value = "tmpWorkDir", required = false) Boolean tmpWorkDir) throws Exception
	{
		User user = getCurrentUser();
		File directory = getDataSetFileDirForManage(request, user, id, tmpWorkDir, false);

		for (int i = 0; i < paths.length; i++)
		{
			File file = FileUtil.getFile(directory, paths[i]);
			FileUtil.deleteFile(file);
		}

		return optSuccessResponseEntity(request);
	}

	protected void setDataSetFilePageAttr(HttpServletRequest request, Model model, String id, Boolean tmpWorkDir)
	{
		model.addAttribute("dataSetDirId", id);

		if (tmpWorkDir != null)
			model.addAttribute("tmpWorkDir", tmpWorkDir.booleanValue());
	}

	protected DirectoryQuerySupport getDataSetDirQuerySupport(File directory)
	{
		return new DirectoryQuerySupport(directory);
	}

	protected File getDataSetFileDirForManage(HttpServletRequest request, User user, String id, Boolean tmpWorkDir,
			boolean create)
			throws Exception
	{
		tmpWorkDir = Boolean.TRUE.equals(tmpWorkDir);
		DataSetEntity entity = null;

		if (!tmpWorkDir)
		{
			entity = getByIdForEdit(this.dataSetEntityService, user, id);

			if (!(entity instanceof DirectoryFileDataSetEntity))
				throw new IllegalInputException();
		}

		File directory = getDataSetFileDir(id, tmpWorkDir, create);
		return directory;
	}

	@RequestMapping(value = "/preview/" + DataSetEntity.DATA_SET_TYPE_SQL, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public TemplateResolvedDataSetResult previewSql(HttpServletRequest request, HttpServletResponse response,
			Model springModel, @RequestBody SqlDataSetPreview preview) throws Throwable
	{
		User user = getCurrentUser();
		SqlDataSetEntity entity = preview.getDataSet();
		
		if(isEmpty(entity))
			throw new IllegalInputException();

		inflateSaveEntity(request, entity);
		trimSqlDataSetEntity(entity);

		// 添加时
		if (StringUtil.isEmpty(entity.getId()))
		{
			inflateSaveAddBaseInfo(request, user, entity);
			checkSaveSqlDataSetEntity(request, user, entity, null);
		}
		// 查看时
		else if (preview.isView())
		{
			entity = (SqlDataSetEntity) getByIdForView(getDataSetEntityService(), user, entity.getId());
		}
		// 编辑时
		else
		{
			String id = entity.getId();

			checkSaveSqlDataSetEntity(request, user, entity,
					new OnceSupplier<>(() ->
					{
						return (SqlDataSetEntity) getByIdForEdit(getDataSetEntityService(), user, id);
					}));
		}
		
		DtbsSourceConnectionFactory connFactory = entity.getDtbsCnFty();
		DtbsSource dtbsSource = (connFactory == null ? null : connFactory.getDtbsSource());
		String dtbsSourceId = (dtbsSource == null ? null : dtbsSource.getId());
		
		if (StringUtil.isEmpty(dtbsSourceId))
			throw new IllegalInputException();

		dtbsSource = getDtbsSourceNotNull(dtbsSourceId);

		DtbsSourceConnectionFactory connectionFactory = new DtbsSourceConnectionFactory(getConnectionSource(),
				dtbsSource);
		entity.setConnectionFactory(connectionFactory);
		entity.setSqlValidator(this.dataSetEntityService.buildSqlValidator(entity));

		DataSetQuery query = convertDataSetQuery(request, response, preview.getQuery(), entity);
		return doPreviewSql(entity, query);
	}

	protected TemplateResolvedDataSetResult doPreviewSql(SqlDataSetEntity entity, DataSetQuery query) throws Exception
	{
		return entity.resolve(query);
	}

	@RequestMapping(value = "/resolveSql", produces = CONTENT_TYPE_HTML)
	@ResponseBody
	public String resolveSql(HttpServletRequest request, HttpServletResponse response,
			Model springModel, @RequestBody ResolveSqlParam resolveSqlParam) throws Throwable
	{
		return resolveSqlTemplate(request, response, resolveSqlParam.getSql(), resolveSqlParam.getParamValues(),
				resolveSqlParam.getDataSetParams());
	}

	@RequestMapping(value = "/preview/" + DataSetEntity.DATA_SET_TYPE_JsonValue, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public TemplateResolvedDataSetResult previewJsonValue(HttpServletRequest request, HttpServletResponse response,
			Model springModel, @RequestBody JsonValueDataSetPreview preview) throws Throwable
	{
		User user = getCurrentUser();
		JsonValueDataSetEntity entity = preview.getDataSet();

		if (isEmpty(entity))
			throw new IllegalInputException();

		inflateSaveEntity(request, entity);

		// 添加时
		if (StringUtil.isEmpty(entity.getId()))
		{
			inflateSaveAddBaseInfo(request, user, entity);
			checkSaveJsonValueDataSetEntity(request, user, entity, null);
		}
		// 查看时
		else if (preview.isView())
		{
			entity = (JsonValueDataSetEntity) getByIdForView(getDataSetEntityService(), user, entity.getId());
		}
		// 编辑时
		else
		{
			String id = entity.getId();

			checkSaveJsonValueDataSetEntity(request, user, entity,
					new OnceSupplier<>(() ->
					{
						return (JsonValueDataSetEntity) getByIdForEdit(getDataSetEntityService(), user, id);
					}));
		}

		DataSetQuery query = convertDataSetQuery(request, response, preview.getQuery(), entity);
		return doPreviewJsonValue(entity, query);
	}

	protected TemplateResolvedDataSetResult doPreviewJsonValue(JsonValueDataSetEntity entity, DataSetQuery query)
			throws Exception
	{
		return entity.resolve(query);
	}

	@RequestMapping(value = "/preview/" + DataSetEntity.DATA_SET_TYPE_JsonFile, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResolvedDataSetResult previewJsonFile(HttpServletRequest request, HttpServletResponse response,
			Model springModel, @RequestBody JsonFileDataSetEntityPreview preview,
			@RequestParam(value = "tmpWorkDirName", required = false) String tmpWorkDirName)
			throws Throwable
	{
		final User user = getCurrentUser();
		JsonFileDataSetEntity entity = preview.getDataSet();

		if (isEmpty(entity))
			throw new IllegalInputException();

		inflateSaveEntity(request, entity);

		// 添加时
		if (StringUtil.isEmpty(entity.getId()))
		{
			inflateSaveAddBaseInfo(request, user, entity);
			checkSaveJsonFileDataSetEntity(request, user, entity, null);
		}
		// 查看时
		else if (preview.isView())
		{
			entity = (JsonFileDataSetEntity) getByIdForView(getDataSetEntityService(), user, entity.getId());
		}
		// 编辑时
		else
		{
			String id = entity.getId();

			checkSaveJsonFileDataSetEntity(request, user, entity,
					new OnceSupplier<>(() ->
					{
						return (JsonFileDataSetEntity) getByIdForEdit(getDataSetEntityService(), user, id);
					}));
		}

		setDirectoryFileDataSetForPreview(user, entity, tmpWorkDirName);

		DataSetQuery query = convertDataSetQuery(request, response, preview.getQuery(), entity);
		return doPreviewJsonFile(entity, query);
	}

	protected ResolvedDataSetResult doPreviewJsonFile(JsonFileDataSetEntity entity, DataSetQuery query) throws Exception
	{
		return entity.resolve(query);
	}

	@RequestMapping(value = "/preview/" + DataSetEntity.DATA_SET_TYPE_Excel, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResolvedDataSetResult previewExcel(HttpServletRequest request, HttpServletResponse response,
			Model springModel, @RequestBody ExcelDataSetEntityPreview preview,
			@RequestParam(value = "tmpWorkDirName", required = false) String tmpWorkDirName) throws Throwable
	{
		final User user = getCurrentUser();
		ExcelDataSetEntity entity = preview.getDataSet();

		if (isEmpty(entity))
			throw new IllegalInputException();

		inflateSaveEntity(request, entity);

		// 添加时
		if (StringUtil.isEmpty(entity.getId()))
		{
			inflateSaveAddBaseInfo(request, user, entity);
			checkSaveExcelDataSetEntity(request, user, entity, null);
		}
		// 查看时
		else if (preview.isView())
		{
			entity = (ExcelDataSetEntity) getByIdForView(getDataSetEntityService(), user, entity.getId());
		}
		// 编辑时
		else
		{
			String id = entity.getId();

			checkSaveExcelDataSetEntity(request, user, entity,
					new OnceSupplier<>(() ->
					{
						return (ExcelDataSetEntity) getByIdForEdit(getDataSetEntityService(), user, id);
					}));
		}

		setDirectoryFileDataSetForPreview(user, entity, tmpWorkDirName);

		DataSetQuery query = convertDataSetQuery(request, response, preview.getQuery(), entity);
		return doPreviewExcel(entity, query);
	}

	protected ResolvedDataSetResult doPreviewExcel(ExcelDataSetEntity entity, DataSetQuery query) throws Exception
	{
		return entity.resolve(query);
	}

	@RequestMapping(value = "/preview/" + DataSetEntity.DATA_SET_TYPE_CsvValue, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public TemplateResolvedDataSetResult previewCsvValue(HttpServletRequest request, HttpServletResponse response,
			Model springModel, @RequestBody CsvValueDataSetPreview preview) throws Throwable
	{
		final User user = getCurrentUser();
		CsvValueDataSetEntity entity = preview.getDataSet();

		if (isEmpty(entity))
			throw new IllegalInputException();

		inflateSaveEntity(request, entity);

		// 添加时
		if (StringUtil.isEmpty(entity.getId()))
		{
			inflateSaveAddBaseInfo(request, user, entity);
			checkSaveCsvValueDataSetEntity(request, user, entity, null);
		}
		// 查看时
		else if (preview.isView())
		{
			entity = (CsvValueDataSetEntity) getByIdForView(getDataSetEntityService(), user, entity.getId());
		}
		// 编辑时
		else
		{
			String id = entity.getId();

			checkSaveCsvValueDataSetEntity(request, user, entity,
					new OnceSupplier<>(() ->
					{
						return (CsvValueDataSetEntity) getByIdForEdit(getDataSetEntityService(), user, id);
					}));
		}

		DataSetQuery query = convertDataSetQuery(request, response, preview.getQuery(), entity);
		return doPreviewCsvValue(entity, query);
	}

	protected TemplateResolvedDataSetResult doPreviewCsvValue(CsvValueDataSetEntity entity, DataSetQuery query)
			throws Exception
	{
		return entity.resolve(query);
	}

	@RequestMapping(value = "/preview/" + DataSetEntity.DATA_SET_TYPE_CsvFile, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public ResolvedDataSetResult previewCsvFile(HttpServletRequest request, HttpServletResponse response,
			Model springModel, @RequestBody CsvFileDataSetEntityPreview preview,
			@RequestParam(value = "tmpWorkDirName", required = false) String tmpWorkDirName) throws Throwable
	{
		final User user = getCurrentUser();
		CsvFileDataSetEntity entity = preview.getDataSet();

		if (isEmpty(entity))
			throw new IllegalInputException();

		inflateSaveEntity(request, entity);

		// 添加时
		if (StringUtil.isEmpty(entity.getId()))
		{
			inflateSaveAddBaseInfo(request, user, entity);
			checkSaveCsvFileDataSetEntity(request, user, entity, null);
		}
		// 查看时
		else if (preview.isView())
		{
			entity = (CsvFileDataSetEntity) getByIdForView(getDataSetEntityService(), user, entity.getId());
		}
		// 编辑时
		else
		{
			String id = entity.getId();

			checkSaveCsvFileDataSetEntity(request, user, entity,
					new OnceSupplier<>(() ->
					{
						return (CsvFileDataSetEntity) getByIdForEdit(getDataSetEntityService(), user, id);
					}));
		}

		setDirectoryFileDataSetForPreview(user, entity, tmpWorkDirName);

		DataSetQuery query = convertDataSetQuery(request, response, preview.getQuery(), entity);
		return doPreviewCsvFile(entity, query);
	}

	protected ResolvedDataSetResult doPreviewCsvFile(CsvFileDataSetEntity entity, DataSetQuery query) throws Exception
	{
		return entity.resolve(query);
	}

	@RequestMapping(value = "/preview/" + DataSetEntity.DATA_SET_TYPE_Http, produces = CONTENT_TYPE_JSON)
	@ResponseBody
	public TemplateResolvedDataSetResult previewHttp(HttpServletRequest request, HttpServletResponse response,
			Model springModel, @RequestBody HttpDataSetEntityPreview preview) throws Throwable
	{
		final User user = getCurrentUser();
		HttpDataSetEntity entity = preview.getDataSet();

		if (isEmpty(entity))
			throw new IllegalInputException();

		inflateSaveEntity(request, entity);

		// 添加时
		if (StringUtil.isEmpty(entity.getId()))
		{
			inflateSaveAddBaseInfo(request, user, entity);
			checkSaveHttpDataSetEntity(request, user, entity, null);
		}
		// 查看时
		else if (preview.isView())
		{
			entity = (HttpDataSetEntity) getByIdForView(getDataSetEntityService(), user, entity.getId());
		}
		// 编辑时
		else
		{
			String id = entity.getId();

			checkSaveHttpDataSetEntity(request, user, entity,
					new OnceSupplier<>(() ->
					{
						return (HttpDataSetEntity) getByIdForEdit(getDataSetEntityService(), user, id);
					}));
		}

		entity.setHttpClient(getDataSetEntityService().buildHttpClient(entity));

		DataSetQuery query = convertDataSetQuery(request, response, preview.getQuery(), entity);
		return doPreviewHttp(entity, query);
	}

	protected TemplateResolvedDataSetResult doPreviewHttp(HttpDataSetEntity entity, DataSetQuery query) throws Exception
	{
		return entity.resolve(query);
	}

	protected String setFormPageTmpWorkDirName(HttpServletRequest request, Model model, DataSetEntity entity)
	{
		String name = IDUtil.uuid();
		model.addAttribute("tmpWorkDirName", name);
		return name;
	};

	protected void setFormPageAttr(HttpServletRequest request, Model model, DataSetEntity entity)
	{
		setFormModel(model, entity);
		addAvailableCharsetNamesIfNeed(model, entity);
	}

	protected void toFormResponseData(HttpServletRequest request, DataSetEntity entity)
	{
		if (entity instanceof SqlDataSetEntity)
		{
			SqlDataSetEntity sqlDataSetEntity = ((SqlDataSetEntity) entity);
			sqlDataSetEntity.setSqlValidator(null);

			DtbsSourceConnectionFactory connFactory = sqlDataSetEntity.getConnectionFactory();
			if (connFactory != null)
			{
				DtbsSource dtbsSource = connFactory.getDtbsSource();
				if (dtbsSource != null)
					dtbsSource.clearPassword();

				connFactory = new DtbsSourceConnectionFactory(connFactory.getConnectionSource(), dtbsSource);
				connFactory.setConnectionSource(null);
				sqlDataSetEntity.setConnectionFactory(connFactory);
			}
		}

		if (entity instanceof DirectoryFileDataSetEntity)
		{
			DirectoryFileDataSetEntity dfDataSetEntity = ((DirectoryFileDataSetEntity) entity);
			dfDataSetEntity.setDirectory(null);
			FileSource fileSource = dfDataSetEntity.getFileSource();
			if (fileSource != null)
				fileSource.setDirectory(null);
		}

		if (entity instanceof HttpDataSetEntity)
			((HttpDataSetEntity) entity).setHttpClient(null);

		if (entity instanceof AbstractResolvableResourceDataSet<?>)
			((AbstractResolvableResourceDataSet<?>) entity).setCache(null);
	}

	protected void toQueryResponseData(HttpServletRequest request, List<DataSetEntity> items)
	{
	}

	protected void inflateSaveEntity(HttpServletRequest request, DataSetEntity entity)
	{
		trimAnalysisProjectAware(entity);

		if (entity instanceof DirectoryFileDataSetEntity)
			trimDirectoryFileDataSetEntity((DirectoryFileDataSetEntity) entity);
	}
	
	protected void addAvailableCharsetNamesIfNeed(Model model, DataSetEntity entity)
	{
		String type = entity.getDataSetType();

		if (DataSetEntity.DATA_SET_TYPE_JsonFile.equals(type) || DataSetEntity.DATA_SET_TYPE_CsvFile.equals(type)
				|| DataSetEntity.DATA_SET_TYPE_Http.equals(type))
		{
			addAvailableCharsetNames(model);
		}
	}

	protected List<String> addAvailableCharsetNames(Model model)
	{
		List<String> names = getAvailableCharsetNames();
		addAttributeForWriteJson(model, "availableCharsetNames", names);

		return names;
	}

	protected void setRequestAnalysisProject(HttpServletRequest request, DataSetEntity entity)
	{
		setRequestAnalysisProjectIfValid(request, this.analysisProjectService, entity);
	}

	protected void moveToDirectoryFileDataSetEntityDir(DirectoryFileDataSetEntity entity,
			String tmpWorkDirName) throws IOException
	{
		File tmpDir = getDataSetFileDir(tmpWorkDirName, true, false);

		if (!tmpDir.exists())
			return;

		File dataSetDirectory = getDataSetEntityService().getDataSetDirectory(entity.getId());
		File[] children = tmpDir.listFiles();

		for (File child : children)
			FileUtil.moveToDir(child, dataSetDirectory);
	}

	protected void setDirectoryFileDataSetForPreview(User user, DirectoryFileDataSetEntity entity, String tmpWorkDirName)
	{
		if (!isEmpty(tmpWorkDirName))
			entity.setDirectory(getDataSetFileDir(tmpWorkDirName, true, false));
		else
			entity.setDirectory(getDataSetFileDir(entity.getId(), false, false));
		
		FileSource dsr = entity.getFileSource();
		if(dsr != null && !isEmpty(dsr.getId()))
		{
			dsr = this.fileSourceService.getById(dsr.getId());
			entity.setFileSource(dsr);
		}
	}

	protected String buildFormView(String dataSetType)
	{
		return "/dataSet/dataSet_form_" + dataSetType;
	}

	protected File getDataSetFileDir(String id, boolean tmpWorkDir, boolean create)
	{
		if (StringUtil.isEmpty(id))
			throw new IllegalInputException();

		if (tmpWorkDir)
		{
			File root = FileUtil.getDirectory(this.tempDirectory, "dataSet", true);
			File dir = FileUtil.getDirectory(root, id, create);
			return dir;
		}
		else
			return getDataSetEntityService().getDataSetDirectory(id);
	}

	protected String resolveSqlTemplate(HttpServletRequest request, HttpServletResponse response, String source,
			Map<String, Object> paramValues, Collection<DataSetParam> dataSetParams)
	{
		DataSetQuery dataSetQuery = getWebDashboardQueryConverter().convert(paramValues, dataSetParams,
				getCurrentUser());
		return DataSetFmkTemplateResolvers.resolveSql(source, new TemplateContext(dataSetQuery.getParamValues()))
				.getResult();
	}

	protected DataSetQuery convertDataSetQuery(HttpServletRequest request, HttpServletResponse response,
			DataSetQuery dataSetQuery, DataSet dataSet)
	{
		return getWebDashboardQueryConverter().convert(dataSetQuery, dataSet, getCurrentUser());
	}

	protected void checkSaveSqlDataSetEntity(HttpServletRequest request,
			User user, SqlDataSetEntity entity, OnceSupplier<SqlDataSetEntity> persist)
	{
		checkSaveEntity(request, user, entity, persist);

		if (isEmpty(entity.getConnectionFactory()))
			throw new IllegalInputException();

		if (isEmpty(entity.getConnectionFactory().getDtbsSource()))
			throw new IllegalInputException();

		if (isEmpty(entity.getConnectionFactory().getDtbsSource().getId()))
			throw new IllegalInputException();

		if (isBlank(entity.getSql()))
			throw new IllegalInputException();

		this.managementSupport.checkSaveRefSupplier(user, entity, persist, (t) ->
		{
			DtbsSourceConnectionFactory connFactory = entity.getDtbsCnFty();
			return (connFactory == null ? null : connFactory.getDtbsSource());

		}, (r) ->
		{
			return r.getTitle();

		}, getDtbsSourceService());
	}

	protected void checkSaveJsonValueDataSetEntity(HttpServletRequest request,
			User user, JsonValueDataSetEntity entity, OnceSupplier<JsonValueDataSetEntity> persist)
	{
		checkSaveEntity(request, user, entity, persist);

		if (isEmpty(entity.getValue()))
			throw new IllegalInputException();
	}

	protected void checkSaveJsonFileDataSetEntity(HttpServletRequest request,
			User user, JsonFileDataSetEntity entity, OnceSupplier<JsonFileDataSetEntity> persist)
	{
		checkSaveEntity(request, user, entity, persist);

		if (isEmpty(entity.getFileName()) && isEmpty(entity.getFileSourceFileName()))
			throw new IllegalInputException();

		checkSaveRefFileSource(request, user, entity, persist);
	}

	protected void checkSaveExcelDataSetEntity(HttpServletRequest request,
			User user, ExcelDataSetEntity entity, OnceSupplier<ExcelDataSetEntity> persist)
	{
		checkSaveEntity(request, user, entity, persist);

		if (isEmpty(entity.getFileName()) && isEmpty(entity.getFileSourceFileName()))
			throw new IllegalInputException();

		checkSaveRefFileSource(request, user, entity, persist);
	}

	protected void checkSaveCsvValueDataSetEntity(HttpServletRequest request,
			User user, CsvValueDataSetEntity entity, OnceSupplier<CsvValueDataSetEntity> persist)
	{
		checkSaveEntity(request, user, entity, persist);

		if (isEmpty(entity.getValue()))
			throw new IllegalInputException();
	}

	protected void checkSaveCsvFileDataSetEntity(HttpServletRequest request,
			User user, CsvFileDataSetEntity entity, OnceSupplier<CsvFileDataSetEntity> persist)
	{
		checkSaveEntity(request, user, entity, persist);

		if (isEmpty(entity.getFileName()) && isEmpty(entity.getFileSourceFileName()))
			throw new IllegalInputException();

		checkSaveRefFileSource(request, user, entity, persist);
	}

	protected void checkSaveHttpDataSetEntity(HttpServletRequest request,
			User user, HttpDataSetEntity entity, OnceSupplier<HttpDataSetEntity> persist)
	{
		checkSaveEntity(request, user, entity, persist);

		if (isEmpty(entity.getUri()))
			throw new IllegalInputException();
	}

	protected void checkSaveEntity(HttpServletRequest request, User user,
			DataSetEntity entity, OnceSupplier<? extends DataSetEntity> persist)
	{
		if (isEmpty(entity.getId()) || isBlank(entity.getName()))
			throw new IllegalInputException();

		checkSaveDataSetParams(request, entity.getParams());
		checkSaveDataSetFields(request, entity.getFields());
		checkSaveRefAnalysisProject(request, user, entity, persist);
	}

	protected void checkSaveDataSetParams(HttpServletRequest request, List<DataSetParam> params)
	{
		if (params == null)
			return;

		// 参数名限定为：不允许忽略大小写的重名。
		// 因为某些数据库是大小写不敏感的，如果不做此限定，存储时会因为违反存唯一约束而报错
		boolean ignoreCase = true;

		for (DataSetParam param : params)
		{
			if (isEmpty(param.getName()))
				throw new OperationMessageException(optMsgFail(request, "paramNameRequired"));
			
			if (NameAwareUtil.findIndexes(params, param.getName(), ignoreCase).size() > 1)
				throw new OperationMessageException(optMsgFail(request, "paramNameMustBeUniqueIgnoreCase"));
		}
	}

	protected void checkSaveDataSetFields(HttpServletRequest request, List<DataSetField> fields)
	{
		Set<String> fullnames = new HashSet<>();
		checkSaveDataSetFields(request, fields, fullnames);
	}

	protected void checkSaveDataSetFields(HttpServletRequest request, List<DataSetField> fields, Set<String> fullnames)
	{
		if (fields == null)
			return;

		// 字段名限定为：不允许忽略大小写的重名。
		// 因为某些数据库是大小写不敏感的，如果不做此限定，存储时会因为违反存唯一约束而报错
		boolean ignoreCase = true;

		for (DataSetField field : fields)
		{
			if (isEmpty(field.getName()))
				throw new OperationMessageException(optMsgFail(request, "fieldNameRequired"));

			if (isEmpty(field.getFullname()))
				throw new OperationMessageException(optMsgFail(request, "fieldFullnameRequired", field.getFullname()));

			if (NameAwareUtil.findIndexes(fields, field.getName(), ignoreCase).size() > 1)
				throw new OperationMessageException(optMsgFail(request, "fieldNameMustBeUniqueIgnoreCase"));
			
			String fullnameLc = field.getFullname().toLowerCase();
			if (fullnames.contains(fullnameLc))
				throw new OperationMessageException(
						optMsgFail(request, "fieldfullnameMustBeUniqueIgnoreCase", field.getFullname()));
			else
				fullnames.add(fullnameLc);

			checkSaveDataSetFields(request, field.getFields(), fullnames);
		}
	}

	protected void trimSqlDataSetEntity(SqlDataSetEntity entity)
	{
		this.managementSupport.trimRef(entity, (t) ->
		{
			DtbsSourceConnectionFactory connFactory = t.getDtbsCnFty();
			return (connFactory == null ? null : connFactory.getDtbsSource());

		}, (t) ->
		{
			t.setDtbsCnFty(null);
		});
	}

	protected void trimDirectoryFileDataSetEntity(DirectoryFileDataSetEntity entity)
	{
		this.managementSupport.trimRef(entity, (t) ->
		{
			return t.getFileSource();
		}, (t) ->
		{
			t.setFileSource(null);
		});
	}

	protected void trimAnalysisProjectAware(AnalysisProjectAwareEntity entity)
	{
		this.analysisProjectAwareSupport.trim(entity);
	}

	@SuppressWarnings("unchecked")
	protected void checkSaveRefAnalysisProject(HttpServletRequest request, User user,
			AnalysisProjectAwareEntity dataSet, Supplier<? extends AnalysisProjectAwareEntity> persist)
	{
		this.analysisProjectAwareSupport.checkSaveSupplier(user, dataSet,
				(Supplier<AnalysisProjectAwareEntity>) persist, getAnalysisProjectService());
	}

	@SuppressWarnings("unchecked")
	protected void checkSaveRefFileSource(HttpServletRequest request, User user,
			DirectoryFileDataSetEntity entity, Supplier<? extends DirectoryFileDataSetEntity> persist)
	{
		this.managementSupport.checkSaveRefSupplier(user, entity, (Supplier<DirectoryFileDataSetEntity>) persist, (t) ->
		{
			return t.getFileSource();

		}, (r) ->
		{
			return r.getName();

		}, getFileSourceService());
	}

	public static class AbstractDataSetPreview<T extends DataSet> implements ControllerForm
	{
		private static final long serialVersionUID = 1L;

		private T dataSet;

		private DataSetQuery query;

		/** 是否查看操作 */
		private boolean view = false;

		public AbstractDataSetPreview()
		{
			super();
		}

		public T getDataSet()
		{
			return dataSet;
		}

		public void setDataSet(T dataSet)
		{
			this.dataSet = dataSet;
		}

		public DataSetQuery getQuery()
		{
			return query;
		}

		public void setQuery(DataSetQuery query)
		{
			this.query = query;
		}

		public boolean isView()
		{
			return view;
		}

		public void setView(boolean view)
		{
			this.view = view;
		}
	}

	public static class SqlDataSetPreview extends AbstractDataSetPreview<SqlDataSetEntity>
	{
		private static final long serialVersionUID = 1L;

		public SqlDataSetPreview()
		{
			super();
		}
	}

	public static class JsonValueDataSetPreview extends AbstractDataSetPreview<JsonValueDataSetEntity>
	{
		private static final long serialVersionUID = 1L;

		public JsonValueDataSetPreview()
		{
			super();
		}
	}

	public static class JsonFileDataSetEntityPreview extends AbstractDataSetPreview<JsonFileDataSetEntity>
	{
		private static final long serialVersionUID = 1L;

		public JsonFileDataSetEntityPreview()
		{
			super();
		}
	}

	public static class ExcelDataSetEntityPreview extends AbstractDataSetPreview<ExcelDataSetEntity>
	{
		private static final long serialVersionUID = 1L;

		public ExcelDataSetEntityPreview()
		{
			super();
		}
	}

	public static class CsvValueDataSetPreview extends AbstractDataSetPreview<CsvValueDataSetEntity>
	{
		private static final long serialVersionUID = 1L;

		public CsvValueDataSetPreview()
		{
			super();
		}
	}

	public static class CsvFileDataSetEntityPreview extends AbstractDataSetPreview<CsvFileDataSetEntity>
	{
		private static final long serialVersionUID = 1L;
	}

	public static class HttpDataSetEntityPreview extends AbstractDataSetPreview<HttpDataSetEntity>
	{
		private static final long serialVersionUID = 1L;

		public HttpDataSetEntityPreview()
		{
			super();
		}
	}

	public static class ResolveSqlParam implements ControllerForm
	{
		private static final long serialVersionUID = 1L;

		private String sql;

		@SuppressWarnings("unchecked")
		private List<DataSetParam> dataSetParams = Collections.EMPTY_LIST;

		@SuppressWarnings("unchecked")
		private Map<String, Object> paramValues = Collections.EMPTY_MAP;

		public ResolveSqlParam()
		{
			super();
		}

		public ResolveSqlParam(String sql)
		{
			super();
			this.sql = sql;
		}

		public String getSql()
		{
			return sql;
		}

		public void setSql(String sql)
		{
			this.sql = sql;
		}

		public List<DataSetParam> getDataSetParams()
		{
			return dataSetParams;
		}

		public void setDataSetParams(List<DataSetParam> dataSetParams)
		{
			this.dataSetParams = dataSetParams;
		}

		public Map<String, Object> getParamValues()
		{
			return paramValues;
		}

		public void setParamValues(Map<String, Object> paramValues)
		{
			this.paramValues = paramValues;
		}
	}

	public static class FileSaveForm implements ControllerForm
	{
		private static final long serialVersionUID = 1L;

		private String filePath;
		private String savePath;

		public FileSaveForm()
		{
			super();
		}

		public String getFilePath()
		{
			return filePath;
		}

		public void setFilePath(String filePath)
		{
			this.filePath = filePath;
		}

		public String getSavePath()
		{
			return savePath;
		}

		public void setSavePath(String savePath)
		{
			this.savePath = savePath;
		}
	}

	public static class FileRenameForm implements ControllerForm
	{
		private static final long serialVersionUID = 1L;

		/** 原路径 */
		private String path;

		/** 新名称 */
		private String name;

		public FileRenameForm()
		{
			super();
		}

		public FileRenameForm(String path, String name)
		{
			super();
			this.path = path;
			this.name = name;
		}

		public String getPath()
		{
			return path;
		}

		public void setPath(String path)
		{
			this.path = path;
		}

		public String getName()
		{
			return name;
		}

		public void setName(String name)
		{
			this.name = name;
		}
	}

	public static class FileMoveForm implements ControllerForm
	{
		private static final long serialVersionUID = 1L;

		/** 原路径 */
		private String path;

		/** 目标目录 */
		private String directory;

		public FileMoveForm()
		{
			super();
		}

		public FileMoveForm(String path, String directory)
		{
			super();
			this.path = path;
			this.directory = directory;
		}

		public String getPath()
		{
			return path;
		}

		public void setPath(String path)
		{
			this.path = path;
		}

		public String getDirectory()
		{
			return directory;
		}

		public void setDirectory(String directory)
		{
			this.directory = directory;
		}
	}
}
