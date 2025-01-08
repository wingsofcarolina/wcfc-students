<script>
    import { onMount, tick } from "svelte";
    import { goto } from "$app/navigation";
    import { user } from '$lib/store.js'
    import { notifier } from '@beyonk/svelte-notifications'
	import VirtualList from 'svelte-tiny-virtual-list';

    let students = $state(null);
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
        const response = await fetch("/api/students/uploaded", {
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
            students = await response.json();
        }
    };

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
    <div class='instructor'>Reports</div>
    <span class="helper" onclick={() => {popup('popupHelp', true)}}>
        <img src="/question.png" />
    </span>

    <ul>
        <li><a href='/api/report/students' target="_blank">All Registered Students</a></li>
        <li><a href='/api/report/instructors' target="_blank">All Registered Instructors</a></li>
        <li><a href='/api/report/instructors/students' target="_blank">All Active Instructors w/Active Students</a></li>
    </ul>
</div>

<div class="popupHelp">
	<div class="close" onclick={() => {popup('popupHelp', false)}}><img class=helper src="/close.png" /></div>
	<div class="helptitle">System Report Page</div>
	<p>
		This page makes available a collection of reports that can be generated. Generally
        these are reports regarding students in the system. However, at least one report is 
        specifically a report on the instructors in the system.
	</p>
    <p>
        Each report is generated as a PDF and is launched in a separate tab in your browser.
        Your browser must be configured to allow the opening of new tabs by the JavaScript
        in the browser which implements this website. Contact Dwight Frye (dfrye@planez.co)
        if you have any problems, issues, or questions.
    </p>
</div>

<style>
    a {
        color: darkblue;
        text-decoration: none;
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