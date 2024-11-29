<script>
    import { onMount } from "svelte";
    import { NotificationDisplay, notifier } from '@beyonk/svelte-notifications'
    import { user } from '$lib/store.js'
    import { getUser } from '$lib/common.js'
    import Students from '$lib/components/Students.svelte'
    import { goto } from "$app/navigation";

    export const prerender = true;

    let students = null;
    let statistics = null;

    // When this page is mounted set the global server
    // value, get a question, and then also get the
    // currently active user (or "Anonymous" if nobody
    // is logged in).
    onMount(async () => {
        getUser();
        getStatistics();
        getStudents();
    });

    const getStatistics = async () => {
        students = null;
        const response = await fetch("/api/statistics", {
            method: "get",
            withCredentials: true,
            headers: {
                Accept: "application/json",
            },
        });
        if (!response.ok) {
            console.log("Status : ", response.status);
            if (response.status == 401) {
                console.log("User not authenticated, redirecting to login");
                goto("login");
            } else {
                notifier.danger("Retrieve of statistics failed.");
            }
        } else {
            statistics = await response.json();
            console.log('Statistics : ', statistics);
        }
    };

    const getStudents = async () => {
        students = null;
        const response = await fetch("/api/students", {
            method: "get",
            withCredentials: true,
            headers: {
                Accept: "application/json",
            },
        });
        if (!response.ok) {
            console.log("Status : ", response.status);
            if (response.status == 401) {
                console.log("User not authenticated, redirecting to login");
                goto("login");
            } else {
                //notifier.danger("Retrieve of student list failed.");
            }
        } else {
            students = await response.json();
        }
    };
</script>

<svelte:head>
    <title>WCFC Student Statistics</title>
</svelte:head>

<div class="presentation">
    {#if $user && $user.anonymous != true}
        {#if students}
            <Students students={students} />
        {/if}
    {:else}
        {#if statistics}
            Number of students : {statistics.count}<br>
            Average hours to solo : {statistics.soloAverage}<br>
            Number of certificates : {statistics.certificate}<br>
            Average hours to certificates : {statistics.certificateAverage}<br>
        {/if}
    {/if}
</div>

