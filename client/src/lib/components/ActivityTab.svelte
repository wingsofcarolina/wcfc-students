<script>
    import { onMount } from "svelte";
    import { goto } from "$app/navigation";
    import { user } from '$lib/store.js'
    import { notifier } from '@beyonk/svelte-notifications'

    let buckets = $state(null);
    // svelte-ignore non_reactive_update
    let instructorId = null;

    // When this page is mounted set the global server
    // value, get a question, and then also get the
    // currently active user (or "Anonymous" if nobody
    // is logged in).
    onMount(async () => {
        if ( ! $user ) goto('/');
        loadStudents();
    });

    const loadStudents = async () => {
        const response = await fetch("/api/students/active", {
            method: "get",
            withCredentials: true,
            headers: {
                Accept: "application/json"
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
            buckets = await response.json();
        }
    };

    function instructorName(instructor) {
        let name = instructor.firstName + ' ' + instructor.lastName;
        instructorId = instructor.wcfcId;
        return name;
    }
</script>

<div class="presentation">
    <div class='instructor'>Active Students</div>
    {#if buckets}
        <table>
            <tbody>

                {#each buckets as bucket}
                    {#if instructorId != bucket.instructor.wcfcId}
                        <tr>
                            <td class=heading colspan=7>{instructorName(bucket.instructor)}</td>
                        </tr>
                        <tr>
                            <th colspan=2>&nbsp;</th>
                            <th>Start</th><th colspan=2>Solo</th><th colspan=2>Checkride</th>
                        </tr>
                        <tr>
                            <th>Name</th><th>Member</th>
                            <th>Date</th><th>Date</th><th>Hours</th><th>Date</th><th>Hours</th>
                        </tr>
                    {/if}
                    <tr>
                        <td class="label">{bucket.student.lastName}, {bucket.student.firstName}</td>
                        <td>{bucket.student.wcfcId}</td>
                        {#if bucket.student.startDate == null}
                            <td>------</td>
                            <td>------</td>
                        {:else}
                            <td>{new Date(bucket.student.startDate).toLocaleDateString("en-US")}</td>
                        {/if}
                        {#if bucket.student.soloDate == null}
                            <td>------</td>
                            <td>------</td>
                        {:else}
                            <td>{new Date(bucket.student.soloDate).toLocaleDateString("en-US")}</td>
                            <td>{bucket.student.soloHours.toFixed(1)}</td>
                        {/if}
                        {#if bucket.student.certificateDate == null}
                            <td>------</td>
                            <td>------</td>
                        {:else}
                            <td>{new Date(bucket.student.certificateDate).toLocaleDateString("en-US")}</td>
                            <td>{bucket.student.certificateHours.toFixed(1)}</td>
                        {/if}
                    </tr>
                {/each}
                                
            </tbody>
        </table>
    {:else}
        buckets seems to be empty, why??
    {/if}
</div>

<style>
    .instructor {
        font-size: 2.0em;
        padding-bottom: 10px;
    }
    .heading {
        font-size: 1.2em;
        font-weight: bold;
        color:teal;
        text-align: left;
        padding-top: 10px;
        border-collapse: separate;
        border-spacing: 0 15px;
    }
    table, th {
        border: 1px solid;
        width: 100%;
    }
    td {
        text-align: center;
        padding: 5px;
        border: 1px solid;
    }
    .label {
        text-align: left;
        font-weight: bold;
    }    
</style>