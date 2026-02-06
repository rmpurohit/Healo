<!--
  HomePage
  
  Landing page with hero section and features.
-->

<script setup lang="ts">
import { RouterLink } from 'vue-router'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseCard from '@/components/ui/BaseCard.vue'

const features = [
  {
    icon: 'M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z',
    title: 'Find Specialists',
    description: 'Browse doctors by specialty, read reviews, and find the perfect match for your healthcare needs.'
  },
  {
    icon: 'M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z',
    title: 'Book Appointments',
    description: 'Schedule appointments online with real-time availability. No phone calls needed.'
  },
  {
    icon: 'M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z',
    title: 'Manage Records',
    description: 'Access your lab reports, share them securely with doctors, and maintain full control.'
  },
  {
    icon: 'M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9',
    title: 'Stay Informed',
    description: 'Receive notifications about appointments, new reports, and important updates.'
  }
]

const specialties = [
  { name: 'General Practice', icon: '🩺' },
  { name: 'Cardiology', icon: '❤️' },
  { name: 'Dermatology', icon: '🔬' },
  { name: 'Orthopedics', icon: '🦴' },
  { name: 'Pediatrics', icon: '👶' },
  { name: 'Neurology', icon: '🧠' }
]
</script>

<template>
  <div>
    <!-- Hero Section -->
    <section class="relative overflow-hidden bg-gradient-to-b from-primary-50 to-white">
      <!-- Background Pattern -->
      <div class="absolute inset-0 opacity-30">
        <svg class="w-full h-full" viewBox="0 0 100 100" preserveAspectRatio="none">
          <defs>
            <pattern id="grid" width="10" height="10" patternUnits="userSpaceOnUse">
              <circle cx="1" cy="1" r="0.5" fill="currentColor" class="text-primary-300" />
            </pattern>
          </defs>
          <rect width="100" height="100" fill="url(#grid)" />
        </svg>
      </div>

      <div class="relative max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20 md:py-28">
        <div class="text-center max-w-3xl mx-auto">
          <h1 class="text-4xl md:text-5xl lg:text-6xl font-display font-bold text-surface-900 leading-tight">
            Your Health,
            <span class="text-gradient">Connected</span>
          </h1>
          <p class="mt-6 text-lg md:text-xl text-surface-600 max-w-2xl mx-auto">
            Find the right doctor, book appointments instantly, and manage your health records — all in one place.
          </p>
          <div class="mt-10 flex flex-col sm:flex-row items-center justify-center gap-4">
            <RouterLink :to="{ name: 'doctors' }">
              <BaseButton variant="primary" size="lg">
                Find a Doctor
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 8l4 4m0 0l-4 4m4-4H3" />
                </svg>
              </BaseButton>
            </RouterLink>
            <RouterLink :to="{ name: 'register' }">
              <BaseButton variant="secondary" size="lg">
                Create Free Account
              </BaseButton>
            </RouterLink>
          </div>
        </div>

        <!-- Stats -->
        <div class="mt-16 grid grid-cols-2 md:grid-cols-4 gap-8 max-w-4xl mx-auto">
          <div class="text-center">
            <div class="text-3xl md:text-4xl font-bold text-primary-600">500+</div>
            <div class="mt-1 text-sm text-surface-500">Verified Doctors</div>
          </div>
          <div class="text-center">
            <div class="text-3xl md:text-4xl font-bold text-primary-600">25+</div>
            <div class="mt-1 text-sm text-surface-500">Specialties</div>
          </div>
          <div class="text-center">
            <div class="text-3xl md:text-4xl font-bold text-primary-600">50K+</div>
            <div class="mt-1 text-sm text-surface-500">Appointments</div>
          </div>
          <div class="text-center">
            <div class="text-3xl md:text-4xl font-bold text-primary-600">98%</div>
            <div class="mt-1 text-sm text-surface-500">Satisfaction</div>
          </div>
        </div>
      </div>
    </section>

    <!-- Specialties Section -->
    <section class="py-16 bg-white">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="text-center mb-12">
          <h2 class="text-3xl font-display font-bold text-surface-900">
            Browse by Specialty
          </h2>
          <p class="mt-3 text-surface-500">
            Find specialists across all medical fields
          </p>
        </div>

        <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-4">
          <RouterLink
            v-for="specialty in specialties"
            :key="specialty.name"
            :to="{ name: 'doctors', query: { specialty: specialty.name } }"
            class="group"
          >
            <BaseCard hover padding="md" class="text-center">
              <div class="text-3xl mb-2">{{ specialty.icon }}</div>
              <div class="text-sm font-medium text-surface-700 group-hover:text-primary-600 transition-colors">
                {{ specialty.name }}
              </div>
            </BaseCard>
          </RouterLink>
        </div>

        <div class="text-center mt-8">
          <RouterLink :to="{ name: 'doctors' }">
            <BaseButton variant="ghost">
              View All Specialties
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
              </svg>
            </BaseButton>
          </RouterLink>
        </div>
      </div>
    </section>

    <!-- Features Section -->
    <section class="py-20 bg-surface-50">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="text-center mb-16">
          <h2 class="text-3xl font-display font-bold text-surface-900">
            Everything You Need
          </h2>
          <p class="mt-3 text-surface-500 max-w-2xl mx-auto">
            A complete platform for managing your healthcare journey
          </p>
        </div>

        <div class="grid md:grid-cols-2 lg:grid-cols-4 gap-8">
          <div
            v-for="(feature, index) in features"
            :key="feature.title"
            class="animate-slide-up"
            :style="{ animationDelay: `${index * 100}ms` }"
          >
            <BaseCard padding="lg" class="h-full">
              <div class="w-12 h-12 bg-primary-100 rounded-xl flex items-center justify-center mb-4">
                <svg class="w-6 h-6 text-primary-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" :d="feature.icon" />
                </svg>
              </div>
              <h3 class="text-lg font-semibold text-surface-900 mb-2">
                {{ feature.title }}
              </h3>
              <p class="text-surface-500 text-sm">
                {{ feature.description }}
              </p>
            </BaseCard>
          </div>
        </div>
      </div>
    </section>

    <!-- CTA Section -->
    <section class="py-20 bg-primary-600">
      <div class="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
        <h2 class="text-3xl md:text-4xl font-display font-bold text-white">
          Ready to Take Control of Your Health?
        </h2>
        <p class="mt-4 text-lg text-primary-100 max-w-2xl mx-auto">
          Join thousands of patients who have simplified their healthcare experience with Healo.
        </p>
        <div class="mt-8">
          <RouterLink :to="{ name: 'register' }">
            <BaseButton 
              variant="secondary" 
              size="lg"
              class="bg-white text-primary-600 hover:bg-primary-50"
            >
              Get Started — It's Free
            </BaseButton>
          </RouterLink>
        </div>
      </div>
    </section>
  </div>
</template>
