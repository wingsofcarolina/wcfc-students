<script>
    export let students;
    import Student from '$lib/components/Student.svelte'
</script>

<table>
    <tr><th colspan=2></th><th>Start</th><th colspan=2>Solo</th><th colspan=2>Checkride</th></tr>
    <tr>
        <th>Name</th><th>Member</th>
        <th>Date</th><th>Date</th><th>Hours</th><th>Date</th><th>Hours</th>
        <th></th>
    </tr>
    {#each students as student}
        <Student student={student} />
    {/each}
</table>

<style>
    table, th {
    border: 1px solid;
    }    
    table {
        border-collapse: collapse;
        width: 100%;
    }
</style>