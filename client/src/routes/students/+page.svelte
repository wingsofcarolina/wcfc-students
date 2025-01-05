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
        const response = await fetch("/api/students/unfinished", {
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
            instructor = reply.instructor;
            students = reply.students;
        }
    };

    function handleChange(e) {
        getStudents();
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

<svelte:head>
    <title>WCFC Student Statistics</title>
</svelte:head>

{#if wcfcId === null}
    <div class="presentation">
        {#if $user && students}
            <div class='instructor'>{instructor.firstName} {instructor.lastName}</div>
            <span class="helper" onclick={() => {popup('popupHelp', true)}}>
                <img src="/question.png" />
            </span>
            <Students students={students} bind:wcfcId={wcfcId} />
        {/if}
    </div>
{:else}
    <StudentInput admin=false bind:wcfcId={wcfcId} on:message={handleChange} />
{/if}

<div class="popupHelp">
	<div class="close" onclick={() => {popup('popupHelp', false)}}><img class=helper src="/close.png" /></div>
	<div class="helptitle">Instructor-Student Page</div>
	<p>
		This page displays the students, for a given instructor, who are actively training. Active
        means they have not earned their private pilot's certificate, and have not been identified
        as having appeared to have stopped their training. Any student who has a lengthy enough gap
        in their flying might be <i>assumed</i> to have quit.
	</p>
	<p>
		The intention of this page is to allow instructors to enter their student's progress milestones,
        specifically the date and flight hours of solo as well as the date and flight hours when they
        earn their private pilot's certificate.
	</p>
	<p>
		<i>However</i>, only staff members explicitly given administrative 
        access to this system can mark a student as no longer being "active". If you have a student whose 
        last flight was months in the past, or who has explicitly informed you they have stopped their
        flight instruction, let one of the administrative staff members know.
	</p>
	<p>
		At this time the staff members who have administrative access to this system are Dwight Frye
        (dfrye@planez.co), Sue Davis (bookkeeper@wingsofcarolina.org), and George Scheer
        (cfi@wingsofcarolina.org).
	</p>
</div>

<style>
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
		height: auto;
        padding-bottom: 1em;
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
