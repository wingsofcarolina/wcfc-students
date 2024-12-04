<script>
    import { onMount } from "svelte";
    import { notifier } from '@beyonk/svelte-notifications'
    import { goto } from "$app/navigation";

    export const prerender = true;

    let statistics = null;

    // When this page is mounted set the global server
    // value, get a question, and then also get the
    // currently active user (or "Anonymous" if nobody
    // is logged in).
    onMount(async () => {
        getStatistics();
    });

    const getStatistics = async () => {
        const response = await fetch("/api/statistics", {
            method: "get",
            withCredentials: true,
            headers: {
                Accept: "application/json",
            },
        });
        if (!response.ok) {
            if (response.status == 401) {
                console.log("User not authenticated, redirecting to login");
                goto("login");
            } else {
                notifier.danger("Retrieve of statistics failed.");
            }
        } else {
            statistics = await response.json();
        }
    };
</script>

<svelte:head>
    <title>WCFC Student Statistics</title>
</svelte:head>

<div class="presentation">
    {#if statistics}
        <div class=start>Starting from : {new Date(statistics.startDate).toLocaleDateString("en-US")}</div>
        Number of students : {statistics.count}<br>
        Number of certificates : {statistics.certificate}<br>
        Average hours to solo : {statistics.soloAverage.toFixed(1)}<br>
        Average hours to certificates : {statistics.certificateAverage.toFixed(1)}<br>
    {/if}
</div>

<style>
    .start {
        font-size: 1.2em;
        font-weight: bold;
    }
</style>
