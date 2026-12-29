<script setup lang="ts">
import {useCounterStore} from '@/store/counter.js'
const useCounter = useCounterStore()
</script>
<template>
  <div class="about">
    <h1>This is an about page</h1>
    <button  @click="useCounter.increment">计数</button>
    <p>{{useCounter.count}}</p>
  </div>
</template>

<style scoped>

</style>
