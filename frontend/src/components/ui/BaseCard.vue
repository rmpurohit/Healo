<!--
  BaseCard Component
  
  A container component for content grouping.
  
  Props:
  - hover: Adds hover effect
  - padding: 'none' | 'sm' | 'md' | 'lg'
-->

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  hover?: boolean
  padding?: 'none' | 'sm' | 'md' | 'lg'
}

const props = withDefaults(defineProps<Props>(), {
  hover: false,
  padding: 'md'
})

const cardClasses = computed(() => {
  const base = props.hover ? 'card-hover' : 'card'
  const paddingMap = {
    none: '',
    sm: 'p-4',
    md: 'p-6',
    lg: 'p-8'
  }
  return `${base} ${paddingMap[props.padding]}`
})
</script>

<template>
  <div :class="cardClasses">
    <slot />
  </div>
</template>
