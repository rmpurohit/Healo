import { onMounted, onUnmounted, type Ref } from 'vue'

/**
 * Composable to detect clicks outside of a referenced element
 *
 * @param elementRef - Ref to the element to monitor
 * @param callback - Function to call when a click occurs outside the element
 */
export function useClickOutside(
  elementRef: Ref<HTMLElement | null>,
  callback: () => void
) {
  function handleClick(event: MouseEvent) {
    if (elementRef.value && !elementRef.value.contains(event.target as Node)) {
      callback()
    }
  }

  onMounted(() => document.addEventListener('click', handleClick, true))
  onUnmounted(() => document.removeEventListener('click', handleClick, true))
}
