const Dashboard = {
    charts: {},
    currentView: 'treasury',

    chartConfigs: {
        treasury: {
            title: '美国国债收益率曲线',
            subtitle: '10年期与2年期国债收益率及利差',
            api: 'usEconomic/get10Minus2YearRates',
            legend: ['10-2差值', '2年期', '10年期'],
            colors: ['#f87171', '#4ade80', '#60a5fa'],
            yAxisName: '收益率 (%)'
        },
        usIndex: {
            title: '美股指数',
            subtitle: '标普500、纳斯达克、道琼斯',
            api: 'usEconomic/getUsIndex',
            legend: ['标普500', '纳斯达克', '道琼斯'],
            colors: ['#60a5fa', '#f472b6', '#34d399'],
            yAxisName: '指数点位'
        },
        chinaIndex: {
            title: 'A股指数',
            subtitle: '上证指数、深证成指、创业板',
            api: 'usEconomic/getChinaIndex',
            legend: ['上证指数', '深证成指', '创业板'],
            colors: ['#fbbf24', '#f97316', '#ef4444'],
            yAxisName: '指数点位'
        },
        economy: {
            title: '宏观经济指标',
            subtitle: 'CPI、PPI、GDP增长率',
            api: 'usEconomic/getEconomyIndex',
            legend: ['CPI', 'PPI', 'GDP'],
            colors: ['#8b5cf6', '#06b6d4', '#10b981'],
            yAxisName: '同比增长率 (%)'
        }
    },

    init: function() {
        this.bindEvents();
        this.initTreasuryChart();
        this.loadTreasuryData();
    },

    bindEvents: function() {
        const navTabs = document.querySelectorAll('.nav-tab');
        navTabs.forEach(tab => {
            tab.addEventListener('click', () => {
                navTabs.forEach(t => t.classList.remove('active'));
                tab.classList.add('active');
                const chartType = tab.dataset.chart;
                this.switchView(chartType);
            });
        });
    },

    switchView: function(chartType) {
        this.currentView = chartType;
        const chartCards = document.querySelectorAll('.chart-card');
        chartCards.forEach(card => {
            if (card.id === chartType + 'Chart') {
                card.classList.remove('hidden');
            } else {
                card.classList.add('hidden');
            }
        });

        if (!this.charts[chartType]) {
            this.initChart(chartType);
        }

        this.loadChartData(chartType);
    },

    initChart: function(chartType) {
        const config = this.chartConfigs[chartType];
        const container = document.getElementById(chartType + 'ChartContainer');
        if (!container) return;

        const chart = echarts.init(container);
        const option = {
            backgroundColor: 'transparent',
            tooltip: {
                trigger: 'axis',
                position: function (pt) {
                    return [pt[0], '10%'];
                },
                backgroundColor: 'rgba(0, 0, 0, 0.8)',
                borderColor: 'rgba(255, 255, 255, 0.1)',
                textStyle: { color: '#fff' }
            },
            legend: {
                data: config.legend,
                top: 10,
                textStyle: { color: 'rgba(255, 255, 255, 0.7)' }
            },
            toolbox: {
                feature: {
                    dataZoom: { yAxisIndex: 'none' },
                    restore: {},
                    saveAsImage: {}
                },
                iconStyle: { borderColor: 'rgba(255, 255, 255, 0.7)' }
            },
            xAxis: {
                type: 'time',
                boundaryGap: false,
                axisLine: { lineStyle: { color: 'rgba(255, 255, 255, 0.2)' } },
                axisLabel: { color: 'rgba(255, 255, 255, 0.5)' },
                splitLine: { show: false }
            },
            yAxis: {
                type: 'value',
                name: config.yAxisName,
                nameTextStyle: { color: 'rgba(255, 255, 255, 0.5)' },
                axisLine: { lineStyle: { color: 'rgba(255, 255, 255, 0.2)' } },
                axisLabel: { color: 'rgba(255, 255, 255, 0.5)' },
                splitLine: { lineStyle: { color: 'rgba(255, 255, 255, 0.1)' } }
            },
            dataZoom: [
                { type: 'inside', start: 90, end: 100 },
                { start: 80, end: 100 }
            ],
            series: config.legend.map((name, index) => ({
                name: name,
                type: 'line',
                smooth: true,
                symbol: 'none',
                lineStyle: { width: 2, color: config.colors[index] },
                areaStyle: { opacity: 0 },
                data: []
            }))
        };
        chart.setOption(option);
        this.charts[chartType] = chart;
    },

    initTreasuryChart: function() {
        this.initChart('treasury');
    },

    loadChartData: function(chartType) {
        const config = this.chartConfigs[chartType];
        const chart = this.charts[chartType];
        if (!chart || !config) return;

        $.ajax({
            url: front.backend + config.api,
            type: 'get',
            success: (res) => {
                if (res.responseCode === 200 && res.result) {
                    this.renderChartData(chartType, res.result);
                    this.updateStats(res.result);
                    this.updateLastTime();
                }
            },
            error: () => {
                console.error('Failed to load data for', chartType);
            }
        });
    },

    loadTreasuryData: function() {
        this.loadChartData('treasury');
    },

    renderChartData: function(chartType, data) {
        const config = this.chartConfigs[chartType];
        const chart = this.charts[chartType];
        if (!chart || !config) return;

        let seriesData;
        if (chartType === 'treasury') {
            seriesData = this.processTreasuryData(data);
        } else {
            seriesData = this.processGenericData(data);
        }

        const option = {
            series: seriesData.map((item, index) => ({
                ...chart.getOption().series[index],
                data: item
            }))
        };
        chart.setOption(option);
    },

    processTreasuryData: function(data) {
        const minusData = [];
        const twoData = [];
        const tenData = [];

        if (data.minusIndex) {
            data.minusIndex.forEach(row => {
                const date = new Date(row.date.replace(/-/g, '/'));
                minusData.push([+date, row.percent]);
            });
        }
        if (data.twoYearIndex) {
            data.twoYearIndex.forEach(row => {
                const date = new Date(row.date.replace(/-/g, '/'));
                twoData.push([+date, row.percent]);
            });
        }
        if (data.tenYearIndex) {
            data.tenYearIndex.forEach(row => {
                const date = new Date(row.date.replace(/-/g, '/'));
                tenData.push([+date, row.percent]);
            });
        }

        return [minusData, twoData, tenData];
    },

    processGenericData: function(data) {
        return [[], [], []];
    },

    updateStats: function(data) {
        const statsRow = document.getElementById('statsRow');
        statsRow.innerHTML = '';

        if (this.currentView === 'treasury' && data.tenYearIndex && data.tenYearIndex.length > 0) {
            const latest = data.tenYearIndex[0];
            const prev = data.tenYearIndex[1] || latest;
            const change = (latest.percent - prev.percent).toFixed(3);

            statsRow.innerHTML = `
                <div class="stat-card">
                    <div class="stat-label">10年期国债收益率</div>
                    <div class="stat-value">${latest.percent}%</div>
                    <div class="stat-change ${change >= 0 ? 'negative' : 'positive'}">
                        ${change >= 0 ? '↑' : '↓'} ${Math.abs(change)}% (今日)
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-label">2年期国债收益率</div>
                    <div class="stat-value">${data.twoYearIndex ? data.twoYearIndex[0].percent : '--'}%</div>
                </div>
                <div class="stat-card">
                    <div class="stat-label">10-2利差</div>
                    <div class="stat-value">${data.minusIndex ? data.minusIndex[0].percent : '--'}%</div>
                </div>
            `;
        }
    },

    updateLastTime: function() {
        const now = new Date();
        const timeStr = now.toLocaleString('zh-CN');
        document.getElementById('updateTime').textContent = '最后更新: ' + timeStr;
    },

    refreshChart: function(chartType) {
        chartType = chartType || this.currentView;
        this.loadChartData(chartType);
    },

    toggleFullscreen: function(cardId) {
        const card = document.getElementById(cardId);
        if (!document.fullscreenElement) {
            card.requestFullscreen().catch(err => {
                console.log('Fullscreen error:', err);
            });
        } else {
            document.exitFullscreen();
        }
    }
};

function refreshChart(chartType) {
    Dashboard.refreshChart(chartType);
}

function toggleFullscreen(cardId) {
    Dashboard.toggleFullscreen(cardId);
}

document.addEventListener('DOMContentLoaded', () => {
    Dashboard.init();
});

window.addEventListener('resize', () => {
    Object.values(Dashboard.charts).forEach(chart => {
        if (chart) chart.resize();
    });
});