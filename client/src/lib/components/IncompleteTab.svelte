<script>
    import { onMount } from "svelte";
    import { goto } from "$app/navigation";
    import { user } from '$lib/store.js'
    import { notifier } from '@beyonk/svelte-notifications'
    import Students from '$lib/components/Students.svelte'
    import StudentInput from '$lib/components/StudentInput.svelte'

    let students = $state(null);
    let wcfcId = $state(null);

    // When this page is mounted set the global server
    // value, get a question, and then also get the
    // currently active user (or "Anonymous" if nobody
    // is logged in).
    onMount(async () => {
        if ( ! $user ) goto('/');
        loadIncomplete();
    });

    const loadIncomplete = async () => {
        students = null;
        const response = await fetch("/api/students/incomplete", {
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
                notifier.danger("Retrieve of student list failed.");
            }
        } else {
            let reply = await response.json();
            students = reply.students;
        }
    };

    function handleMessage(event) {
        console.log('Changed : ', event.detail);
        loadIncomplete();
        wcfcId = null;
    }
</script>

{#if wcfcId === null}
    <div class="presentation">
        {#if $user && students}
            <div class='instructor'>Incomplete Students</div>
            <Students admin=true students={students} bind:wcfcId={wcfcId} />
        {/if}
    </div>
{:else}
    <StudentInput bind:wcfcId={wcfcId} on:message={handleMessage}/>
{/if}

<style>
    .instructor {
        font-size: 2.0em;
        padding-bottom: 10px;
    }
</style>