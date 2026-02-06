<!--
  AppFooter Component
  
  Application footer with links and copyright.
-->

<script setup lang="ts">
const currentYear = new Date().getFullYear()
</script>

<template>
  <footer class="bg-surface-900 text-surface-300">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <div class="grid grid-cols-2 md:grid-cols-4 gap-8">
        <!-- Brand -->
        <div class="col-span-2 md:col-span-1">
          <div class="flex items-center gap-2 mb-4">
            <div class="w-8 h-8 bg-primary-500 rounded-lg flex items-center justify-center">
              <svg class="w-4 h-4 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
              </svg>
            </div>
            <span class="font-display font-bold text-white">Healo</span>
          </div>
          <p class="text-sm text-surface-400 max-w-xs">
            Connecting patients with healthcare professionals for better health outcomes.
          </p>
        </div>

        <!-- For Patients -->
        <div>
          <h4 class="font-semibold text-white mb-4">For Patients</h4>
          <ul class="space-y-2 text-sm">
            <li>
              <RouterLink to="/doctors" class="hover:text-white transition-colors">
                Find a Doctor
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/register" class="hover:text-white transition-colors">
                Create Account
              </RouterLink>
            </li>
            <li>
              <a href="#" class="hover:text-white transition-colors">
                How It Works
              </a>
            </li>
          </ul>
        </div>

        <!-- For Doctors -->
        <div>
          <h4 class="font-semibold text-white mb-4">For Doctors</h4>
          <ul class="space-y-2 text-sm">
            <li>
              <RouterLink to="/register" class="hover:text-white transition-colors">
                Join Healo
              </RouterLink>
            </li>
            <li>
              <a href="#" class="hover:text-white transition-colors">
                Practice Benefits
              </a>
            </li>
            <li>
              <a href="#" class="hover:text-white transition-colors">
                Resources
              </a>
            </li>
          </ul>
        </div>

        <!-- Support -->
        <div>
          <h4 class="font-semibold text-white mb-4">Support</h4>
          <ul class="space-y-2 text-sm">
            <li>
              <a href="#" class="hover:text-white transition-colors">
                Help Center
              </a>
            </li>
            <li>
              <a href="#" class="hover:text-white transition-colors">
                Contact Us
              </a>
            </li>
            <li>
              <a href="#" class="hover:text-white transition-colors">
                Privacy Policy
              </a>
            </li>
          </ul>
        </div>
      </div>

      <!-- Bottom -->
      <div class="mt-12 pt-8 border-t border-surface-800">
        <p class="text-sm text-surface-500 text-center">
          © {{ currentYear }} Healo. All rights reserved.
        </p>
      </div>
    </div>
  </footer>
</template>
