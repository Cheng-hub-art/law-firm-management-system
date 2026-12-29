<template>
  <el-select
    v-model="selectedValue"
    filterable
    remote
    clearable
    :remote-method="remoteSearch"
    :loading="loading"
    placeholder="请选择律师"
    :style="{ width: width }"
    @change="onChange"
  >
    <el-option v-for="item in options" :key="item.id" :label="item.name" :value="Number(item.id)" />
  </el-select>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from "vue";
import { getListApi } from "@/api/lawyer/index.ts";

// 宽度默认100%(表单里用)，搜索栏里传固定宽度
const props = withDefaults(defineProps<{ modelValue?: number; width?: string }>(), {
  modelValue: undefined,
  width: "100%",
});
const emit = defineEmits(["update:modelValue"]);

const selectedValue = ref<number | undefined>(props.modelValue);
const options = ref<any[]>([]);
const loading = ref(false);

// 外部值变化同步内部选中值(重置表单时)
watch(
  () => props.modelValue,
  (val) => {
    selectedValue.value = val;
  }
);

// 加载律师列表
const load = async (name?: string) => {
  loading.value = true;
  try {
    const res = await getListApi({ currentPage: 1, pageSize: 100, name: name || "", total: 0 });
    if (res && res.code == 200) {
      options.value = res.data.records || [];
    }
  } catch (e) {}
  loading.value = false;
};
// 远程搜索
const remoteSearch = (query: string) => load(query);
// 选中改变
const onChange = (val: number | undefined) => emit("update:modelValue", val);

onMounted(() => load());
</script>

<style scoped></style>
