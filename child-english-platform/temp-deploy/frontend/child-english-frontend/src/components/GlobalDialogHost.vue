<template>
  <transition name="global-dialog-fade">
    <div
      v-if="state.visible"
      class="global-dialog-overlay"
      @click.self="handleOverlayClick"
    >
      <div class="global-dialog" role="dialog" aria-modal="true" @click.stop>
        <div class="global-dialog-header">
          <div class="global-dialog-title-wrap">
            <span class="global-dialog-icon" :class="state.variant">{{ icon }}</span>
            <p class="global-dialog-title">{{ state.title }}</p>
          </div>
          <button v-if="state.closable" class="global-dialog-close" @click="handleCancel">×</button>
        </div>

        <div class="global-dialog-body">
          <p class="global-dialog-message">{{ state.message }}</p>
        </div>

        <div class="global-dialog-footer">
          <button
            v-if="state.type === 'confirm'"
            class="btn ghost"
            @click="handleCancel"
          >
            {{ state.cancelText }}
          </button>
          <button class="btn" :class="state.type === 'confirm' ? 'danger' : 'primary'" @click="handleConfirm">
            {{ state.confirmText }}
          </button>
        </div>
      </div>
    </div>
  </transition>
</template>

<script setup>
import { computed, onUnmounted, watch } from 'vue';
import { getDialogState, resolveDialog } from '@/services/dialogService';

const state = getDialogState();

const icon = computed(() => {
  if (state.variant === 'success') return '✓';
  if (state.variant === 'error') return '×';
  if (state.variant === 'warning') return '!';
  return 'i';
});

function handleConfirm() {
  resolveDialog(true);
}

function handleCancel() {
  resolveDialog(false);
}

function handleOverlayClick() {
  if (state.closeOnOverlay) {
    handleCancel();
  }
}

watch(
  () => state.visible,
  (visible) => {
    if (visible) {
      document.body.style.overflow = 'hidden';
    } else {
      document.body.style.overflow = '';
    }
  }
);

onUnmounted(() => {
  document.body.style.overflow = '';
});
</script>

<style scoped>
.global-dialog-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 3000;
  padding: 20px;
}

.global-dialog {
  width: min(520px, 100%);
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
  overflow: hidden;
}

.global-dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 20px 12px 20px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.global-dialog-title-wrap {
  display: flex;
  align-items: center;
  gap: 12px;
}

.global-dialog-icon {
  width: 34px;
  height: 34px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  user-select: none;
}

.global-dialog-icon.info {
  background: rgba(52, 152, 219, 0.14);
  color: #1f78b4;
}

.global-dialog-icon.success {
  background: rgba(39, 174, 96, 0.14);
  color: #1e874b;
}

.global-dialog-icon.warning {
  background: rgba(241, 196, 15, 0.18);
  color: #8a6d00;
}

.global-dialog-icon.error {
  background: rgba(231, 76, 60, 0.14);
  color: #c0392b;
}

.global-dialog-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
}

.global-dialog-close {
  background: none;
  border: none;
  font-size: 28px;
  color: #7f8c8d;
  cursor: pointer;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  transition: background 0.2s, color 0.2s;
}

.global-dialog-close:hover {
  background: rgba(0, 0, 0, 0.06);
  color: #2c3e50;
}

.global-dialog-body {
  padding: 16px 20px;
}

.global-dialog-message {
  margin: 0;
  font-size: 15px;
  line-height: 1.6;
  color: #5d6d7e;
  white-space: pre-wrap;
}

.global-dialog-footer {
  padding: 12px 20px 20px 20px;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.btn {
  border: none;
  border-radius: 12px;
  padding: 10px 16px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s, transform 0.1s;
}

.btn:active {
  transform: translateY(1px);
}

.btn.primary {
  background: #3498db;
  color: #fff;
}

.btn.primary:hover {
  background: #2980b9;
}

.btn.danger {
  background: #e74c3c;
  color: #fff;
}

.btn.danger:hover {
  background: #c0392b;
}

.btn.ghost {
  background: rgba(0, 0, 0, 0.06);
  color: #2c3e50;
}

.btn.ghost:hover {
  background: rgba(0, 0, 0, 0.1);
}

.global-dialog-fade-enter-active,
.global-dialog-fade-leave-active {
  transition: opacity 0.18s ease;
}

.global-dialog-fade-enter-from,
.global-dialog-fade-leave-to {
  opacity: 0;
}
</style>
