<template>
  <div class="dashboard">
    <h1>📊 Report Dashboard</h1>
    <p>High-level inventory and request/issue reports.</p>

    <!-- We’ll fill these widgets next -->
    <ul>
      <li>Total assets</li>
      <li>Available vs Assigned vs In Repair vs Retired</li>
      <li>Pending requests</li>
      <li>Open issues by urgency</li>
    </ul>

    <button @click="$router.push('/admin-dashboard')">⬅ Back to Admin Dashboard</button>
  </div>
</template>

<script>
export default {
  name: "AdminReportDashboard",
};
</script>

<style scoped>
.dashboard { padding: 16px; }
ul { margin: 12px 0; }
button { margin-top: 12px; }
</style>
