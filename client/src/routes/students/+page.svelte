<script>
    import { onMount } from "svelte";
    import { goto } from "$app/navigation";
    import { notifier } from '@beyonk/svelte-notifications'
    import { user } from '$lib/store.js'
    import Students from '$lib/components/Students.svelte'
    import StudentInput from '$lib/components/StudentInput.svelte'

    let students = $state(null);
    let instructor = $state(null);

    let wcfcId = $state(null);

    // When this page is mounted set the global server
    // value, get a question, and then also get the
    // currently active user (or "Anonymous" if nobody
    // is logged in).
    onMount(async () => {
        if ( ! $user ) goto('/');
        getStudents();
    });

    const getStudents = async () => {
        students = null;
        instructor = null;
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
                notifier.danger("Retrieve of student list failed.");
            }
        } else {
            let reply = await response.json();
            instructor = reply.instructor;
            students = reply.students;
        }
    };

    function handleChange() {
        console.log("handleChange()", toggleStatus);
    }
</script>

<svelte:head>
    <title>WCFC Student Statistics</title>
</svelte:head>

{#if wcfcId === null}
    <div class="presentation">
        {#if $user && students}
            <div class='instructor'>{instructor.firstName} {instructor.lastName}</div>
            <Students students={students} bind:wcfcId={wcfcId} />
        {/if}
    </div>
{:else}
    <StudentInput bind:wcfcId={wcfcId} />
{/if}

<style>
    .instructor {
        font-size: 2.0em;
        padding-bottom: 10px;
    }
</style>
