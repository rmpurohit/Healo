<!--
  LoadingSpinner Component
  
  A loading indicator component.
-->

<script setup lang="ts">
interface Props {
  size?: 'sm' | 'md' | 'lg'
  color?: 'primary' | 'white'
}

const props = withDefaults(defineProps<Props>(), {
  size: 'md',
  color: 'primary'
})

const sizeClasses = {
  sm: 'w-4 h-4 border-2',
  md: 'w-6 h-6 border-2',
  lg: 'w-10 h-10 border-3'
}

const colorClasses = {
  primary: 'border-surface-200 border-t-primary-600',
  white: 'border-white/30 border-t-white'
}
</script>

<template>
  <div
    :class="[
      'animate-spin rounded-full',
      sizeClasses[props.size],
      colorClasses[props.color]
    ]"
  />
</template>
