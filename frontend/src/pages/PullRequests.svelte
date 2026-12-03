<script lang="ts">
    import {router} from "svelte-spa-router";
    import {getPullRequest} from "../api/pullRequest/pullRequest";
    import {getReviews} from "../api/review/reviews";
    import PullRequestItem from "../components/reviews/PullRequestItem.svelte";
    import {startPolling} from "../lib/polling";
    import {gitProvider} from "../lib/stores.svelte";
    import type {PullRequest} from "../types/PullRequest";
    import type {Review} from "../types/Review";

    let query = $derived(new URLSearchParams(router.querystring));
    let repoId = $derived(Number(query.get("repo")) || 0);
    // pr=12 dans l'URL : on n'affiche que cette PR
    let prNumber = $derived(Number(query.get("pr")) || 0);

    let pullRequests: PullRequest[] = $state([]);
    let loading: boolean = $state(true);
    let error: string = $state("");

    let reviews: Review[] = $state([]);
    let reviewError: string = $state("");

    $effect(() => {
        const provider = gitProvider.selected ?? undefined;

        return startPolling(
            () => getReviews(provider),
            (data) => {
                reviews = data as Review[];
                reviewError = "";
                return true;
            },
            (message) => reviewError = message
        );
    });

    async function load(repo: number, number: number, isCancelled: () => boolean) {
        loading = true;
        error = "";
        pullRequests = [];

        if (!repo) {
            error = "Aucun dépôt spécifié.";
            loading = false;
            return;
        }

        try {
            const all = await getPullRequest(repo);
            if (isCancelled()) return;
            pullRequests = number ? all.filter(p => p.number === number) : all;
        } catch {
            if (isCancelled()) return;
            error = "Impossible de récupérer les Pull Requests.";
        }
        loading = false;
    }

    $effect(() => {
        let cancelled = false;
        load(repoId, prNumber, () => cancelled);
        return () => {
            cancelled = true;
        };
    });
</script>

<div>
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2>Pull Requests</h2>
        <a class="btn btn-sm btn-outline-secondary" href="#/repositories">
            ← Retour aux dépôts
        </a>
    </div>

    {#if reviewError}
        <div class="alert alert-warning">{reviewError}</div>
    {/if}

    {#if loading}
        <p>Chargement des Pull Requests...</p>
    {:else if error}
        <div class="alert alert-danger">{error}</div>
    {:else if pullRequests.length === 0}
        <div class="alert alert-secondary">Aucune Pull Request pour ce dépôt.</div>
    {:else}
        {#each pullRequests as pr (pr.pullId)}
            <PullRequestItem
                    {pr}
                    {repoId}
                    reviews={reviews.filter(r => r.pullRequestId === pr.pullId)}
            />
        {/each}
    {/if}
</div>