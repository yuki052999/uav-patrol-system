<template>
  <div v-if="!isLoggedIn" class="login-container">
    <el-card class="login-box" shadow="always">
      <template #header><h2 style="text-align: center; margin: 0;">🚁 交通无人机指挥系统</h2></template>
      <el-form :model="loginForm" label-width="0">
        <el-form-item>
          <el-input v-model="loginForm.username" placeholder="请输入账号 (如: admin)" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码 (默认: 123456)" show-password @keyup.enter="handleLogin" />
        </el-form-item>
        <el-button type="primary" style="width: 100%; height: 45px; font-size: 16px;" @click="handleLogin">安全登录认证</el-button>
      </el-form>
      <p style="font-size: 12px; color: #909399; margin-top: 20px; text-align: center;">局域网受限访问 · 内部隔离网络</p>
    </el-card>
  </div>

  <el-container v-else style="height: 100vh; background: #f0f2f5;">
    <el-aside width="240px" style="background: #001529; color: white;">
      <div style="padding: 20px; text-align: center; font-size: 18px; font-weight: bold; border-bottom: 1px solid #1f2d3d;">
        🚁 测绘大队指挥中心
      </div>
      <el-menu :default-active="activeIndex" active-text-color="#ffd04b" background-color="#001529" text-color="#fff" @select="handleMenuSelect">
        <el-menu-item index="1"><el-icon><Location /></el-icon><span>实时监控大屏</span></el-menu-item>
        <el-menu-item v-if="currentUser.role !== '观察员'" index="2"><el-icon><Box /></el-icon><span>无人机资产管理</span></el-menu-item>
        <el-menu-item index="3"><el-icon><DataLine /></el-icon><span>巡检记录与数据</span></el-menu-item>
        <el-menu-item index="4"><el-icon><Setting /></el-icon><span>系统设置与日志</span></el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="background: white; border-bottom: 1px solid #ddd; display: flex; align-items: center; justify-content: space-between;">
        <span style="font-weight: bold;">海南省海口市 - 交通无人机巡检系统</span>
        <div style="display: flex; align-items: center; gap: 15px;">
          <el-tag type="success" effect="dark">MySQL 数据库连线中</el-tag>
          <div style="display: flex; align-items: center;">
            <el-avatar :size="32" style="background: #409EFF; margin-right: 8px;"><el-icon><User /></el-icon></el-avatar>
            <span style="font-size: 14px; margin-right: 15px;"><b>{{ currentUser.role }}</b> ({{ currentUser.username }})</span>
            <el-button size="small" type="danger" plain @click="handleLogout">退出登录</el-button>
          </div>
        </div>
      </el-header>

      <el-main style="padding: 20px; overflow-y: auto;">
        
        <div v-show="activeIndex === '1'">
          <el-row :gutter="20">
            <el-col :span="14">
              <el-card shadow="always" :body-style="{ padding: '0px' }">
                <template #header><div style="display: flex; align-items: center;"><el-icon style="margin-right: 8px;"><MapLocation /></el-icon><span>上帝视角实时图层</span></div></template>
                <div id="uav-map" style="height: 650px; width: 100%;"></div>
              </el-card>
            </el-col>

            <el-col :span="10">
              <el-card shadow="always" style="margin-bottom: 20px;">
                <template #header><div style="display: flex; align-items: center;"><el-icon style="margin-right: 8px;"><Position /></el-icon><span style="font-weight: bold;">任务规划 (MySQL 动态地点)</span></div></template>
                <div style="display: flex; flex-wrap: wrap; gap: 10px;">
                  <el-button v-for="point in patrolPoints" :key="point.id" size="small" plain type="primary" @click="addPointToRoute(point)">
                    <el-icon style="margin-right: 4px;"><LocationInformation /></el-icon> {{ point.name }}
                  </el-button>
                  <span v-if="patrolPoints.length === 0" style="color: #909399; font-size: 12px;">正在连接数据库拉取地点...</span>
                </div>
                <div style="margin-top: 15px; border-top: 1px dashed #ebeef5; padding-top: 15px;">
                  <p style="font-size: 13px; color: #606266; margin-bottom: 10px;">
                    <b>已选航点：</b> 
                    <span v-if="tempTaskPath.length === 0" style="color: #909399;">点击上方按钮添加航线起点自动匹配战机</span>
                    <span v-else style="color: #67C23A; font-weight: bold;">{{ tempTaskPath.map(p => p.name).join(' ➔ ') }}</span>
                  </p>

                  <div v-if="tempTaskPath.length > 0" style="margin-bottom: 15px;">
                    <b style="font-size: 13px; color: #606266;">指派执行战机：</b>
                    <el-select v-model="selectedUavId" size="small" placeholder="请选择一架空闲无人机" style="width: 100%; margin-top: 5px;">
                      <el-option v-for="uav in uavList" :key="uav.id" :label="uav.uavName" :value="uav.id">
                        <span style="float: left">{{ uav.uavName }}</span>
                        <span style="float: right; color: #8492a6; font-size: 12px">
                          🔋 {{ uav.telemetry ? Math.floor(uav.telemetry.battery) + '%' : '未知' }} | {{ uav.status === 1 ? '可用' : '检修' }}
                        </span>
                      </el-option>
                    </el-select>
                  </div>

                  <el-button v-if="tempTaskPath.length > 1" type="success" style="width: 100%;" :disabled="currentUser.role === '观察员'" @click="saveNewTask">
                    <el-icon style="margin-right: 5px;"><Upload /></el-icon> {{ currentUser.role === '观察员' ? '无权限下发' : '生成并下发巡检任务' }}
                  </el-button>
                </div>
              </el-card>

              <el-card shadow="always">
                <template #header>
                  <div style="display: flex; justify-content: space-between; align-items: center;">
                    <span>实时任务调度台 (战备监控)</span>
                    <el-button type="primary" size="small" @click="fetchData"><el-icon><Refresh /></el-icon></el-button>
                  </div>
                </template>
                <el-table :data="uavList" stripe style="width: 100%" height="280px" size="small">
                  <el-table-column prop="uavName" label="呼号" width="100" />
                  
                  <el-table-column label="实时遥测数据 (电量/高度)" min-width="220">
                    <template #default="scope">
                      <div v-if="scope.row.telemetry">
                        <div style="display: flex; align-items: center; margin-bottom: 4px;">
                          <span style="font-size: 12px; width: 40px;">🔋 电量</span>
                          <el-progress :percentage="Math.floor(scope.row.telemetry.battery)" :status="scope.row.telemetry.battery < 20 ? 'exception' : 'success'" style="flex: 1;" />
                        </div>
                        <div style="font-size: 12px; color: #606266;">
                          📍 高度: <b>{{ scope.row.telemetry.alt.toFixed(1) }} m</b> | 🚀 速度: <b>{{ scope.row.telemetry.speed.toFixed(1) }} m/s</b>
                        </div>
                      </div>
                      <span v-else style="color:#909399; font-size: 12px;">等待链路...</span>
                    </template>
                  </el-table-column>

                  <el-table-column label="指令与回放" width="130" align="center">
                    <template #default="scope">
                      <el-button-group style="margin-bottom: 5px;">
                        <el-button size="small" type="primary" :disabled="currentUser.role === '观察员'" @click="sendCmd(scope.row.uavName, '起飞')">起飞</el-button>
                        <el-button size="small" type="warning" :disabled="currentUser.role === '观察员'" @click="sendCmd(scope.row.uavName, '返航')">返航</el-button>
                      </el-button-group>
                      <el-button size="small" type="success" link @click="viewReport(scope.row.id, scope.row.uavName)">巡检回放</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <div v-show="activeIndex === '2'">
          <el-card shadow="always">
            <template #header>
              <div style="display: flex; justify-content: space-between; align-items: center;">
                <h2 style="margin:0; font-size: 18px;">📦 无人机资产与设备台账</h2>
                <el-button type="primary" @click="showAddUavModal = true"><el-icon style="margin-right: 5px;"><Plus /></el-icon> 新设备入库登记</el-button>
              </div>
            </template>
            <el-table :data="uavList" border stripe style="width: 100%" height="550px">
              <el-table-column prop="id" label="资产编号" width="100" align="center" />
              <el-table-column prop="uavName" label="设备呼号" width="180" />
              <el-table-column label="设备型号" width="180"><template #default>大疆 Matrice 300 RTK</template></el-table-column>
              <el-table-column label="健康状态" width="120" align="center">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" effect="dark">{{ scope.row.status === 1 ? '健康 / 可用' : '故障检修' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="维保提醒监测" min-width="200">
                <template #default="scope">
                  <span :style="{ color: scope.row.status === 1 ? '#67C23A' : '#F56C6C', fontWeight: 'bold' }">
                    <el-icon style="vertical-align: middle; margin-right: 5px;"><Warning /></el-icon>
                    {{ scope.row.status === 1 ? '距下次例行维保：60天' : '警告：动力电机异常，需紧急排查' }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="操作权限" width="150" align="center">
                <template #default="scope">
                  <el-button size="small" type="danger" plain :disabled="currentUser.role !== '超级管理员'" @click="deleteUav(scope.row.id)">资产报废注销</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>

        <div v-show="activeIndex === '3'">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-card shadow="always" style="margin-bottom: 20px;">
                <template #header><b style="font-size: 16px;">📈 重点路段车流量趋势</b></template>
                <div id="traffic-chart" style="height: 300px; width: 100%;"></div>
              </el-card>
            </el-col>
            <el-col :span="12">
              <el-card shadow="always" style="margin-bottom: 20px;">
                <template #header><b style="font-size: 16px;">📊 巡检任务类型分布</b></template>
                <div id="task-pie-chart" style="height: 300px; width: 100%;"></div>
              </el-card>
            </el-col>
          </el-row>

          <el-card shadow="always">
            <template #header>
              <div style="display: flex; justify-content: space-between; align-items: center;">
                <div style="display: flex; align-items: center; gap: 15px;">
                  <b style="font-size: 16px;">🗄️ 历史巡检数据库 (物理真分页)</b>
                  <el-input v-model="searchRouteName" placeholder="按航线名称时空检索..." style="width: 250px" clearable @clear="fetchHistoryPage" @keyup.enter="fetchHistoryPage" />
                  <el-button type="primary" size="small" @click="fetchHistoryPage">精准检索</el-button>
                </div>
                <el-button type="success" size="small" @click="fetchHistoryPage">刷新全部</el-button>
              </div>
            </template>
            <el-table :data="allHistoryList" border stripe style="width: 100%" height="250px">
              <el-table-column prop="id" label="记录ID" width="80" align="center" />
              <el-table-column prop="uavId" label="执行机编号" width="100" align="center" />
              <el-table-column prop="routeName" label="航线名称" width="200" />
              <el-table-column prop="taskType" label="任务类型" width="120" />
              <el-table-column prop="trafficDataSnapshot" label="路况采集快照" min-width="250" />
            </el-table>
            <div style="margin-top: 15px; display: flex; justify-content: flex-end;">
              <el-pagination v-model:current-page="historyPage" :page-size="historyPageSize" :total="historyTotal" @current-change="fetchHistoryPage" layout="total, prev, pager, next" background />
            </div>
          </el-card>
        </div>

        <div v-show="activeIndex === '4'">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-card shadow="always" style="margin-bottom: 20px; height: 280px;">
                <template #header><b style="font-size: 16px;"><el-icon><Monitor /></el-icon> 服务器与网络探针</b></template>
                <div style="line-height: 2.2; font-size: 14px;">
                  <p><b>部署环境：</b> <el-tag type="success" size="small">企业内部局域网</el-tag></p>
                  <p><b>公网隔离状态：</b> <span style="color: #67C23A; font-weight: bold;">已物理隔离 (安全)</span></p>
                  <p><b>WebSocket 延迟：</b> <span style="color: #409EFF; font-weight: bold;">12 ms</span></p>
                  <p><b>鉴权机制：</b> JWT Token 安全拦截</p>
                </div>
              </el-card>
            </el-col>
            <el-col :span="16">
              <el-card shadow="always" style="margin-bottom: 20px; height: 280px;">
                <template #header><b style="font-size: 16px;"><el-icon><User /></el-icon> 账号与角色权限</b></template>
                <el-table :data="userRoleList" stripe size="small" style="width: 100%" height="180px">
                  <el-table-column prop="username" label="登录账号" width="120" />
                  <el-table-column prop="role" label="系统角色" width="150">
                    <template #default="scope"><el-tag :type="scope.row.role === '超级管理员' ? 'danger' : (scope.row.role === '调度员' ? 'primary' : 'info')">{{ scope.row.role }}</el-tag></template>
                  </el-table-column>
                  <el-table-column prop="permissions" label="功能访问权限" min-width="250" />
                </el-table>
              </el-card>
            </el-col>
          </el-row>
          <el-card shadow="always">
            <template #header><b style="font-size: 16px;"><el-icon><Clock /></el-icon> 系统关键操作审计日志</b></template>
            <el-table :data="systemLogList" border stripe style="width: 100%" height="280px">
              <el-table-column prop="time" label="操作时间" width="180" />
              <el-table-column prop="operator" label="操作员" width="120" />
              <el-table-column prop="ip" label="终端 IP" width="150" />
              <el-table-column prop="action" label="操作行为" width="150"><template #default="scope"><el-tag :type="scope.row.type" effect="plain">{{ scope.row.action }}</el-tag></template></el-table-column>
              <el-table-column prop="detail" label="详细记录" min-width="300" />
            </el-table>
            <div style="margin-top: 15px; display: flex; justify-content: flex-end;">
              <el-pagination v-model:current-page="logPage" :page-size="logPageSize" :total="logTotal" @current-change="fetchLogPage" layout="total, prev, pager, next" background />
            </div>
          </el-card>
        </div>
      </el-main>
    </el-container>

    <el-dialog v-model="showAddUavModal" title="🆕 新增无人机设备入库登记" width="450px" @close="resetUavForm">
      <el-form ref="uavFormRef" :model="newUavForm" :rules="uavRules" label-width="100px">
        <el-form-item label="设备呼号" prop="uavName"><el-input v-model="newUavForm.uavName" placeholder="例如：天眼-06号" /></el-form-item>
        <el-form-item label="初始坐标" prop="currentLocation"><el-input v-model="newUavForm.currentLocation" placeholder="格式：经度,纬度" /></el-form-item>
        <el-form-item label="初始状态" prop="status">
          <el-select v-model="newUavForm.status" style="width: 100%">
            <el-option label="健康 / 可用 (1)" :value="1" /><el-option label="故障 / 检修 (0)" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer><el-button @click="showAddUavModal = false">取消</el-button><el-button type="primary" @click="submitNewUav">确认入库</el-button></template>
    </el-dialog>

    <el-dialog v-model="showModal" :title="currentUavName + ' - 巡检报告回放'" width="600px">
      <div style="text-align: center; margin-bottom: 20px; border: 2px solid #000; border-radius: 4px; overflow: hidden; position: relative;">
        <img :src="currentImageUrl" style="width: 100%; display: block;" alt="无人机实时抓拍画面" />
        <div style="position: absolute; top: 10px; left: 10px; color: lime; font-family: monospace; text-align: left; background: rgba(0,0,0,0.6); padding: 5px; border-radius: 2px;">
          CAM_01 | HD_STREAM<br />GPS: 110.331, 20.031<br />ALT: 120m | REC 🔴
        </div>
      </div>
      <el-timeline>
        <el-timeline-item v-for="record in currentRecords" :key="record.id" :timestamp="record.taskType" placement="top" color="#409eff">
          <el-card><h4>{{ record.routeName }}</h4><p>数据: <b style="color: #f56c6c;">{{ record.trafficDataSnapshot }}</b></p></el-card>
        </el-timeline-item>
      </el-timeline>
      <template #footer><el-button @click="showModal = false">关闭回放</el-button></template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
// 🌟 核心：引入我们封装好的企业级 request
import request from './utils/request' 
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import { Location, LocationInformation, Position, MapLocation, Box, DataLine, Setting, User, Refresh, Upload, Plus, Warning, Monitor, Clock } from '@element-plus/icons-vue'

// ================= 🌟 1. 核心状态 =================
const isLoggedIn = ref(false), loginForm = ref({ username: '', password: '' }), currentUser = ref({});
const activeIndex = ref('1'), uavList = ref([]), patrolPoints = ref([]);
const selectedUavId = ref(null), tempTaskPath = ref([]), allHistoryList = ref([]);
const systemLogList = ref([]), userRoleList = ref([]);
// 🌟 配合真分页新增的总数变量
const historyPage = ref(1), historyPageSize = ref(10), historyTotal = ref(0); 
const logPage = ref(1), logPageSize = ref(10), logTotal = ref(0);
const searchRouteName = ref('');
const showAddUavModal = ref(false), newUavForm = ref({ uavName: '', currentLocation: '110.331,20.031', status: 1 });
const uavRules = { uavName: [{ required: true, message: '请输入设备呼号！', trigger: 'blur' }], currentLocation: [{ required: true, message: '请输入坐标！', trigger: 'blur' }] };
const uavFormRef = ref(null);

const showModal = ref(false), currentRecords = ref([]), currentUavName = ref('');
const currentImageUrl = ref(''); 
let map = null, markersGroup = null, ws = null, telemetryTimer = null, animationTimer = null, tempPolyline = null, tempMarkers = [], movingMarker = null, currentPolyline = null;
const uavIcon = L.icon({ iconUrl: 'https://cdn-icons-png.flaticon.com/512/683/683525.png', iconSize: [30, 30], iconAnchor: [15, 15] });

const droneImages = [
  'https://images.unsplash.com/photo-1449844908441-8829872d2607?q=80&w=800&auto=format&fit=crop', 
  'https://images.unsplash.com/photo-1544620347-c4fd4a3d5957?q=80&w=800&auto=format&fit=crop', 
  'https://images.unsplash.com/photo-1515549832467-8783363e19b6?q=80&w=800&auto=format&fit=crop', 
  'https://images.unsplash.com/photo-1474408013289-54fb2b662363?q=80&w=800&auto=format&fit=crop'  
];

// ================= 🌟 3. 菜单与图表 =================
const handleMenuSelect = (index) => {
  activeIndex.value = index;
  if (index === '1') { setTimeout(() => { if (map) map.invalidateSize(); }, 100); }
  else if (index === '3') { fetchHistoryPage(); nextTick(() => { initCharts(); }); }
  else if (index === '4') { fetchSystemData(); }
};

const initCharts = () => {
  request.get('/dashboard/taskPie').then(r => {
    const pieDom = document.getElementById('task-pie-chart');
    if (pieDom) echarts.init(pieDom).setOption({ tooltip: { trigger: 'item' }, series: [{ name: '任务类型', type: 'pie', radius: '60%', data: r.data.data }] });
  });
  request.get('/dashboard/trafficLine').then(r => {
    const lineDom = document.getElementById('traffic-chart');
    if (lineDom) {
      const xDays = r.data.data.map(item => item.day_name), yBridge = r.data.data.map(item => item.bridge_traffic), yMall = r.data.data.map(item => item.mall_traffic);
      echarts.init(lineDom).setOption({
        tooltip: { trigger: 'axis' }, legend: { data: ['世纪大桥', '国贸商圈'], bottom: 0 },
        xAxis: { type: 'category', data: xDays }, yAxis: { type: 'value' },
        series: [{ name: '世纪大桥', type: 'line', data: yBridge, smooth: true }, { name: '国贸商圈', type: 'line', data: yMall, smooth: true }]
      });
    }
  });
};

// ================= 🌟 4. 数据请求核心逻辑 =================
const handleLogin = () => {
  if (!loginForm.value.username || !loginForm.value.password) return ElMessage.warning("请输入账号密码！");
  request.post('/dashboard/login', loginForm.value).then(res => {
    isLoggedIn.value = true; 
    currentUser.value = res.data.data;
    // 🌟 核心：保存后端颁发的 Token 令牌
    localStorage.setItem('uav_token', res.data.data.token);
    ElMessage.success(`登录成功，身份：${currentUser.value.role}`);
    nextTick(() => { initMap(); fetchData(); initWebSocket(); startTelemetrySimulation(); });
  });
};

const handleLogout = () => { 
    isLoggedIn.value = false; loginForm.value = { username: '', password: '' }; 
    localStorage.removeItem('uav_token'); // 清除 Token
    if(ws) ws.close(); if(telemetryTimer) clearInterval(telemetryTimer); 
};

const fetchData = () => {
  request.get('/uav/list').then(r => { uavList.value = r.data.data; renderUavs(); });
  request.get('/dashboard/points').then(r => { patrolPoints.value = r.data.data.map(p => ({ id: p.id, name: p.name, coords: [p.lat, p.lng] })); });
};

// 🌟 对接真分页：历史记录
const fetchHistoryPage = () => {
  request.get(`/patrol/page?page=${historyPage.value}&size=${historyPageSize.value}&routeName=${searchRouteName.value}`).then(res => { 
      allHistoryList.value = res.data.data.records; 
      historyTotal.value = res.data.data.total; // 绑定总数
  });
};

// 🌟 对接真分页：系统审计日志
const fetchLogPage = () => {
  request.get(`/dashboard/logs/page?page=${logPage.value}&size=${logPageSize.value}`).then(res => { 
      systemLogList.value = res.data.data.records; 
      logTotal.value = res.data.data.total;
  });
};

const fetchSystemData = () => {
  request.get('/dashboard/users').then(res => { userRoleList.value = res.data.data; });
  fetchLogPage();
};

const recommendBestUav = (startPoint) => {
  const tLat = startPoint.coords[0], tLng = startPoint.coords[1];
  let best = null, minD = Infinity;
  uavList.value.forEach(u => {
    if (u.status === 1 && u.telemetry && u.telemetry.battery > 50) {
      const c = u.currentLocation.split(','), uLng = parseFloat(c[0]), uLat = parseFloat(c[1]);
      const d = Math.pow(uLat-tLat, 2) + Math.pow(uLng-tLng, 2);
      if(d < minD){ minD = d; best = u; }
    }
  });
  if(best){ selectedUavId.value = best.id; ElMessage.success(`🤖 智能算法已自动指派: ${best.uavName}`); }
  else { selectedUavId.value = null; }
};

const addPointToRoute = (p) => {
  if (tempTaskPath.value.length > 0 && tempTaskPath.value[tempTaskPath.value.length - 1].id === p.id) return;
  tempTaskPath.value.push(p);
  if (tempTaskPath.value.length === 1) recommendBestUav(p);
  const path = tempTaskPath.value.map(i => i.coords);
  if (tempPolyline) map.removeLayer(tempPolyline);
  if (path.length > 1) tempPolyline = L.polyline(path, { color: '#67C23A', weight: 4, dashArray: '8, 8' }).addTo(map);
  const m = L.circleMarker(p.coords, { radius: 6, color: '#67C23A', fillColor: '#fff', weight: 3 }).addTo(map).bindTooltip(p.name, { permanent: true, direction: 'right' }).openTooltip();
  tempMarkers.push(m); map.panTo(p.coords);
};

const saveNewTask = () => {
  if(!selectedUavId.value) return ElMessage.warning("请选择指派的战机！");
  const coords = tempTaskPath.value.map(p => `${p.coords[1]},${p.coords[0]}`).join(';');
  const data = { uavId: selectedUavId.value, routeName: tempTaskPath.value.map(p=>p.name).join('-')+' 巡检', taskType: '应急调度', routeCoordinates: coords, trafficDataSnapshot: '数据采集中' };
  request.post('/patrol/add', data).then(() => {
    ElMessage.success("任务已下发"); tempTaskPath.value = []; selectedUavId.value = null;
    if(tempPolyline) map.removeLayer(tempPolyline); tempMarkers.forEach(m=>map.removeLayer(m)); tempMarkers=[]; fetchData();
  });
};

// 🌟 核心升级：对接后端的真实指令下发接口，记录操作审计
const sendCmd = (n, c) => {
    request.post('/dashboard/command', { uavName: n, command: c, operator: currentUser.value.username }).then(res => {
        ElMessage.success(res.data.data || `指令下发成功: ${n} -> ${c}`);
    });
};

const submitNewUav = () => { uavFormRef.value.validate((valid) => { if (valid) request.post('/uav/add', newUavForm.value).then(() => { ElMessage.success('入库成功'); showAddUavModal.value = false; fetchData(); }); }); };
const resetUavForm = () => { if (uavFormRef.value) uavFormRef.value.resetFields(); newUavForm.value = { uavName: '', currentLocation: '110.331,20.031', status: 1 }; };
const deleteUav = (id) => { ElMessageBox.confirm('确定要注销吗？').then(() => { request.delete(`/uav/delete/${id}`).then(() => fetchData()); }); };

const initMap = () => { if(!document.getElementById('uav-map')) return; map = L.map('uav-map').setView([20.031, 110.331], 13); L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png').addTo(map); markersGroup = L.layerGroup().addTo(map); };
const renderUavs = () => { if(!markersGroup) return; markersGroup.clearLayers(); uavList.value.forEach(u => { const c = u.currentLocation.split(','); L.circleMarker([parseFloat(c[1]), parseFloat(c[0])], { color: u.status===1?'#409EFF':'#F56C6C', radius: 9 }).addTo(markersGroup).bindTooltip(u.uavName); }); };

const startTelemetrySimulation = () => {
  telemetryTimer = setInterval(() => {
    uavList.value.forEach(u => {
      if (u.status === 1) {
        if (!u.telemetry) u.telemetry = { battery: Math.floor(Math.random() * 75) + 20, alt: 120, speed: 10, warned: false };
        u.telemetry.battery -= (Math.random() * 1.0 + 0.5);
        if (u.telemetry.battery < 0) u.telemetry.battery = 0;
        u.telemetry.alt = 120 + (Math.random() * 6 - 3); u.telemetry.speed = 10 + (Math.random() * 2 - 1);
        if (u.telemetry.battery < 20 && !u.telemetry.warned) {
          u.telemetry.warned = true; 
          ElNotification({ title: '🚨 严重警告', message: `${u.uavName} 电量极低，已自动接管并返航！`, type: 'error', duration: 8000 });
        }
      }
    });
  }, 2000);
};

const startFlightAnimation = (path) => {
  if (movingMarker) map.removeLayer(movingMarker);
  if (animationTimer) clearInterval(animationTimer);
  movingMarker = L.marker(path[0], { icon: uavIcon }).addTo(map);
  let step = 0; const totalSteps = path.length;
  animationTimer = setInterval(() => {
    if (step < totalSteps) { movingMarker.setLatLng(path[step]); step++; } 
    else { clearInterval(animationTimer); ElMessage.success("回放完毕"); }
  }, 800); 
};

const viewReport = (id, name) => {
  currentUavName.value = name;
  request.get('/patrol/list').then(r => {
    const records = r.data.data.filter(rec => rec.uavId === id); 
    currentRecords.value = records; 
    if (records.length > 0) {
      const routeStr = records[records.length - 1].routeName || '';
      if (routeStr.includes('夜间')) currentImageUrl.value = droneImages[2];
      else if (routeStr.includes('大桥') || routeStr.includes('跨海')) currentImageUrl.value = droneImages[3]; 
      else if (routeStr.includes('商圈') || routeStr.includes('拥堵')) currentImageUrl.value = droneImages[1]; 
      else currentImageUrl.value = droneImages[0]; 
    } else currentImageUrl.value = droneImages[0];
    showModal.value = true;
    if (records.length > 0 && records[records.length - 1].routeCoordinates) {
      if (currentPolyline) map.removeLayer(currentPolyline);
      const path = records[records.length - 1].routeCoordinates.split(';').map(i => [parseFloat(i.split(',')[1]), parseFloat(i.split(',')[0])]);
      currentPolyline = L.polyline(path, { color: '#F56C6C', weight: 4 }).addTo(map);
      map.fitBounds(currentPolyline.getBounds()); startFlightAnimation(path); 
    }
  });
};

const initWebSocket = () => { ws = new WebSocket('ws://localhost:8080/ws/uav'); ws.onmessage = (event) => { if (event.data === 'REFRESH') setTimeout(() => fetchData(), 500); }; ws.onclose = () => setTimeout(() => initWebSocket(), 3000); };
onMounted(() => { if (isLoggedIn.value) { initMap(); fetchData(); initWebSocket(); startTelemetrySimulation(); } });
onUnmounted(() => { ws && ws.close(); if (animationTimer) clearInterval(animationTimer); if (telemetryTimer) clearInterval(telemetryTimer); });
</script>

<style>
body { margin: 0; padding: 0; }
.login-container { height: 100vh; display: flex; align-items: center; justify-content: center; background: #2d3a4b; }
.login-box { width: 400px; padding: 20px; border-radius: 8px; }
.el-header { --el-header-height: 60px; }
.leaflet-top { z-index: 1000 !important; }
.el-dialog__header { border-bottom: 1px solid #ebeef5; margin-right: 0; padding-bottom: 15px; }
</style>