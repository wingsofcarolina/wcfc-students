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

	function popup(classname, toggle) {
		var y = document.getElementsByClassName(classname);
		if (toggle) {
			// Turn on the display
			y[0].style.visibility = 'visible';
		} else {
			// Turn off the display
			y[0].style.visibility = 'hidden';
		}
	}

	function closeonescape(e) {
		if (!e) e = window.event;
		var keyCode = e.code || e.key;
		if (keyCode == 'Escape') {
			popup('popupHelp', false);
		}
	}      
</script>

<svelte:window on:keydown={(e) => closeonescape(e)} />

<div class="presentation">
    <div class='instructor'>Active Students</div>
    <span class="helper" onclick={() => {popup('popupHelp', true)}}>
        <img src="/question.png" />
    </span>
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
</div>

<div class="popupHelp">
	<div class="close" onclick={() => {popup('popupHelp', false)}}><img class=helper src="/close.png" /></div>
	<div class="helptitle">Instructor Activity Page</div>
	<p>
		This page displays each instructor and every student actively training with that 
        particular instructor. This gives us a snapshot of all the primary training activity 
        under way at the club.
	</p>
	<p>
		In the past there has been no central location recording flight instructor student 
        assignment. One side-effect of this initiative is that we now have that sort of
        information stored in a central location.
	</p>
</div>

<style>
    .heading {
        font-size: 1.2em;
        font-weight: bold;
        color:teal;
        text-align: left;
        padding-top: 10px;
    }
    table, th {
        border: 1px solid;
        width: 100%;
        border-collapse: collapse;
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

    .instructor {
        display:inline-block;
        font-size: 2.0em;
        padding-bottom: 10px;
    }
	.helper {
		color: black;
		margin-left: 10px;
        cursor: pointer;
	}
	.popupHelp {
		visibility: hidden;
		position: fixed;
		width: 60%;
		height: 60%;
		left: 50%;
		top: 50%;
		transform: translate(-50%, -50%);
		border-radius: 25px;
		background: rgba(255, 255, 255, 1);
		border: 3px solid teal;
	}
	.popupHelp p {
		margin-left: 30px;
		margin-right: 30px;
		margin-bottom: 5px;
	}
	.helptitle {
		text-align: center;
		text-decoration: underline;
		font-size: 2em;
		color: teal;
		padding-top: 2em;
		padding-bottom: 0.5em;
	}
	.close {
		float: right;
		margin: 20px;
	}     
</style>