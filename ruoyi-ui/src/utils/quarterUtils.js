// 季度工具函数
export function getQuarterOptions() {
  const quarters = [];
  const currentYear = new Date().getFullYear();
  const currentMonth = new Date().getMonth() + 1; // 获取当前月份（1-12）
  const currentQuarter = Math.ceil(currentMonth / 3); // 计算当前季度

  // 从2024年开始到当前年份的前一年，生成所有季度
  for (let year = 2024; year < currentYear; year++) {
    for (let q = 1; q <= 4; q++) {
      const quarter = `${year}Q${q}`;
      quarters.push(quarter);
    }
  }

  // 为当年生成季度，直到当前季度
  for (let q = 1; q <= currentQuarter; q++) {
    const quarter = `${currentYear}Q${q}`;
    quarters.push(quarter);
  }

  return quarters;
}

export function getCurrentQuarter() {
  const now = new Date();
  const year = now.getFullYear();
  const month = now.getMonth() + 1;

  const quarter = Math.ceil(month / 3);
  return `${year}Q${quarter}`;
}

export function isQuarterDisabled(quarter) {
  const currentQuarter = getCurrentQuarter();
  return quarter !== currentQuarter;
}
