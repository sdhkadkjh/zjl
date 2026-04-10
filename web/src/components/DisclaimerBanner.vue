<template>
  <div class="disclaimer">
    <svg class="disclaimer-icon" width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
      <circle cx="12" cy="12" r="10"/>
      <line x1="12" y1="8" x2="12" y2="12"/>
      <line x1="12" y1="16" x2="12.01" y2="16"/>
    </svg>
    <span>本系统提供的健康信息仅供参考，不能替代专业医疗建议、诊断或治疗。如有健康问题，请及时咨询专业医疗人员。</span>
  </div>
</template>

<style scoped>
.disclaimer {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 24px;
  background: rgba(251, 191, 36, 0.04);
  border-bottom: 1px solid rgba(251, 191, 36, 0.08);
  font-size: 11.5px;
  color: rgba(251, 191, 36, 0.55);
  flex-shrink: 0;
  justify-content: center;
}

.disclaimer-icon {
  flex-shrink: 0;
  opacity: 0.7;
}
</style>
