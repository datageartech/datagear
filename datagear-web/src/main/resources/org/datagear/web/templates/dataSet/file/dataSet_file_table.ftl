<#--
 *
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
 *
-->
<#include "../../include/page_import.ftl">
<#include "../../include/html_doctype.ftl">
<html>
<head>
<#include "../../include/html_head.ftl">
<title>
	<@spring.message code='dataSetFile' />
	<#include "../../include/html_request_action_suffix.ftl">
	<#include "../../include/html_app_name_suffix.ftl">
</title>
</head>
<body class="p-card no-border h-screen m-0">
<#include "../../include/page_obj.ftl">
<div id="${pid}" class="page page-manager page-table h-full flex flex-column overflow-auto">
	<div class="page-header grid grid-nogutter align-items-center p-1 flex-grow-0">
		<div class="col-12 mb-1">
			<#include "../../include/page_directory_breadcrumb.ftl">
		</div>
		<div class="col-12" :class="pm.isSelectAction ? 'md:col-6' : 'md:col-4'">
			<#include "../../include/page_search_form_directory.ftl">
		</div>
		<div class="operations col-12 flex gap-1 flex-wrap md:justify-content-end" :class="pm.isSelectAction ? 'md:col-6' : 'md:col-8'">
			<p-button label="<@spring.message code='confirm' />" @click="onSelect" v-if="pm.isSelectAction"></p-button>
			
			<p-button label="<@spring.message code='upload' />" @click="onUpload" v-if="!pm.isReadonlyAction"></p-button>
			<p-button label="<@spring.message code='rename' />" @click="onRename" v-if="!pm.isReadonlyAction"></p-button>
			<p-button label="<@spring.message code='move' />" @click="onMove" v-if="!pm.isReadonlyAction"></p-button>
			<p-button label="<@spring.message code='download' />" @click="onDownload" v-if="!pm.isSelectAction"></p-button>
			<p-button label="<@spring.message code='delete' />" @click="onDelete" class="p-button-danger" v-if="!pm.isReadonlyAction"></p-button>
		</div>
	</div>
	<div class="page-content flex-grow-1 overflow-auto">
		<p-datatable :value="pm.items" :scrollable="true" scroll-height="flex"
			:paginator="pm.paginator" :paginator-template="pm.paginatorTemplate" :first="pm.pageRecordIndex"
			:rows="pm.rowsPerPage" :current-page-report-template="pm.pageReportTemplate"
			:rows-per-page-options="pm.rowsPerPageOptions" :loading="pm.loading"
			:lazy="true" :total-records="pm.totalRecords" @page="onPaginator($event)"
			sort-mode="multiple" :multi-sort-meta="pm.multiSortMeta" @sort="onSort($event)"
			:resizable-columns="true" column-resize-mode="expand"
			v-model:selection="pm.selectedItems" :selection-mode="pm.selectionMode" data-key="path" striped-rows>
			<p-column :selection-mode="pm.selectionMode" :frozen="true" class="col-check"></p-column>
			<p-column field="path" header="<@spring.message code='id' />" :hidden="true"></p-column>
			<p-column field="displayName" header="<@spring.message code='name' />" :sortable="true" class="col-desc">
				<template #body="{data}">
					<div class="underline" v-if="data.directory">
						<span @click="submitSearchFormForQueryPath(data.path)">{{data.displayName}}</span>
					</div>
					<div v-else>
						{{data.displayName}}
					</div>
				</template>
			</p-column>
			<p-column field="size" header="<@spring.message code='size' />" :sortable="true" class="col-row-number"></p-column>
			<p-column field="displayLastModified" header="<@spring.message code='modifyDate' />" :sortable="true" class="col-datetime col-last"></p-column>
		</p-datatable>
	</div>
	<#include "../../include/page_foot.ftl">
</div>
<#include "../../include/page_manager.ftl">
<#include "../../include/page_table.ftl">
<#include "include/dataSet_file_tmpWorkDir.ftl">
<script>
(function(po)
{
	po.i18n.confirmDelSelectedAsk = "<@spring.message code='confirmDeleteFileAsk' />";
	
	po.dataSetDirId = "${dataSetDirId}";
	po.onlyDirectory = ("${(onlyDirectory!false)?string('true', 'false')}"  == "true");
	po.inflateEntityActionIdPropName = "path";
	po.inflateEntityActionIdParamName = "path";
	
	po.isMultipleQueryOrder = function(){ return false; };
	
	po.setupAjaxTable(po.addTmpWorkDirParam("/dataSet/file/"+encodeURIComponent(po.dataSetDirId)+"/pagingQueryData"),
	{
		multiSortMeta: [ {field: "displayName", order: 1} ]
	});
	
	po.vueMethod(
	{
		onUpload: function()
		{
			var dir = po.getDirQueryPath();
			po.handleAddAction(po.addTmpWorkDirParam(
					"/dataSet/file/"+encodeURIComponent(po.dataSetDirId)+"/upload?saveDir="+encodeURIComponent(dir)));
		},
		
		onRename: function()
		{
			po.handleOpenOfAction(po.addTmpWorkDirParam("/dataSet/file/"+encodeURIComponent(po.dataSetDirId)+"/rename"));
		},

		onMove: function()
		{
			po.handleOpenOfAction(po.addTmpWorkDirParam("/dataSet/file/"+encodeURIComponent(po.dataSetDirId)+"/move"));
		},
		
		onDownload: function()
		{
			po.handleOpenOfsAction(po.addTmpWorkDirParam("/dataSet/file/"+encodeURIComponent(po.dataSetDirId)+"/download"), { target: "_blank" });
		},
		
		onDelete: function()
		{
			po.handleDeleteAction(po.addTmpWorkDirParam("/dataSet/file/"+encodeURIComponent(po.dataSetDirId)+"/delete"));
		},
		
		onSelect: function()
		{
			po.handleSelectAction();
		}
	});
	
	if(po.onlyDirectory)
	{
		var pm = po.vuePageModel();
		pm.searchForm.onlyDirectory = true;
	}
})
(${pid});
</script>
<#include "../../include/page_vue_mount.ftl">
</body>
</html>