<!--
  BaseBadge Component
  
  A badge/tag component for status indicators.
-->

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  variant?: 'primary' | 'success' | 'warning' | 'danger' | 'neutral'
  size?: 'sm' | 'md'
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'neutral',
  size: 'md'
})

const badgeClasses = computed(() => {
  const variantClass = `badge-${props.variant}`
  const sizeClass = props.size === 'sm' ? 'text-xs px-2 py-0.5' : ''
  return `badge ${variantClass} ${sizeClass}`
})
</script>

<template>
  <span :class="badgeClasses">
    <slot />
  </span>
</template>
