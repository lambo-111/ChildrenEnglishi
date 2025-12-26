import { userService } from '@/services/userService';

export const permissionDirective = {
  mounted(el, binding) {
    const required = binding.value;
    if (!required) {
      return;
    }

    const has = userService.hasPermission(required);
    if (!has) {
      el.style.display = 'none';
    }
  },
  updated(el, binding) {
    const required = binding.value;
    if (!required) {
      el.style.display = '';
      return;
    }

    const has = userService.hasPermission(required);
    el.style.display = has ? '' : 'none';
  }
};
