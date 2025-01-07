<script>
    import { onMount } from "svelte";
	import { notifier } from '@beyonk/svelte-notifications';

    let summary = null;

    // When this page is mounted set the global server
    // value, get a question, and then also get the
    // currently active user (or "Anonymous" if nobody
    // is logged in).
    onMount(async () => {
        getSummary();
    });

    const getSummary = async () => {
        const response = await fetch("/api/stat/summary", {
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
                notifier.danger("Retrieve of summary failed.");
            }
        } else {
            summary = await response.json();
            console.log(summary);
        }
    };
</script>
<div class="presentation">
    {#if summary}
        <div class=start>Earliest entry : {new Date(summary.startDate).toLocaleDateString("en-US")}</div>
        Number of students : {summary.count}<br>
        Number of did not finish : {summary.withdrewCount}<br>
        Number of certificates : {summary.certificateCount}<br>
        Average hours to solo : {summary.soloAverage.toFixed(1)}<br>
        Min -- Max hours to solo : {summary.minSoloHours.toFixed(1)} -- {summary.maxSoloHours.toFixed(1)}<br>
        Average hours to certificate : {summary.certificateAverage.toFixed(1)}<br>
        Min -- Max hours to certificate : {summary.minCertificateHours.toFixed(1)} -- {summary.maxCertificateHours.toFixed(1)}<br>
    {/if}
</div>

<style>
    .start {
        font-size: 1.2em;
        font-weight: bold;
    }
</style>