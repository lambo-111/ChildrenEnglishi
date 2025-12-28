import { reactive } from 'vue';

const state = reactive({
  visible: false,
  type: 'alert',
  title: '提示',
  message: '',
  confirmText: '确定',
  cancelText: '取消',
  closable: true,
  closeOnOverlay: true,
  variant: 'info',
  _resolve: null
});

function openDialog(next) {
  state.visible = true;
  state.type = next.type;
  state.title = next.title ?? '提示';
  state.message = next.message ?? '';
  state.confirmText = next.confirmText ?? '确定';
  state.cancelText = next.cancelText ?? '取消';
  state.closable = next.closable ?? true;
  state.closeOnOverlay = next.closeOnOverlay ?? (next.type === 'alert');
  state.variant = next.variant ?? (next.type === 'confirm' ? 'warning' : 'info');

  return new Promise((resolve) => {
    state._resolve = resolve;
  });
}

export function showAlert(options) {
  return openDialog({
    type: 'alert',
    ...options
  }).then(() => undefined);
}

export function showConfirm(options) {
  return openDialog({
    type: 'confirm',
    closeOnOverlay: options?.closeOnOverlay ?? false,
    ...options
  });
}

export function getDialogState() {
  return state;
}

export function resolveDialog(result) {
  const resolve = state._resolve;
  state.visible = false;
  state._resolve = null;
  if (resolve) {
    resolve(result);
  }
}
