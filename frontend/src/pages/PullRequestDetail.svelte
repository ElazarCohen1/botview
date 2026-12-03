<script lang="ts">
    import {router} from "svelte-spa-router";
    import {getPullRequest} from "../api/pullRequest/pullRequest";
    import {getReviews} from "../api/review/reviews";
    import AnalysisDots from "../components/review/AnalysisDots.svelte";
    import ReviewStatusBadge from "../components/review/ReviewStatusBadge.svelte";
    import {startPolling} from "../lib/polling";
    import {gitProvider} from "../lib/stores.svelte";
    import type {PullRequest} from "../types/PullRequest";
    import type {Review} from "../types/Review";

    let {params}: { params?: { id?: string } } = $props();

    let pullId = $derived(Number(params?.id));
    // #/pull-requests/12?repo=3
    let repoParam = $derived(Number(new URLSearchParams(router.querystring).get("repo")) || undefined);

    let pullRequest: PullRequest | null = $state(null);
    let prLoading: boolean = $state(false);
    let prError: string = $state("");

    let allReviews: Review[] = $state([]);
    let reviewsLoading: boolean = $state(true);
    let reviewError: string = $state("");

    // reviews de cette PR, la plus récente en premier
    let reviews = $derived(
        allReviews
            .filter(r => r.pullRequestId === pullId)
            .sort((a, b) => Date.parse(b.createdAt) - Date.parse(a.createdAt))
    );
    let latest = $derived(reviews.at(0));

    // le dépôt vient de l'URL, sinon d'une review de la PR
    let repoId = $derived(repoParam ?? latest?.repositoryId);

    $effect(() => {
        const id = pullId;
        const repo = repoId;

        pullRequest = null;
        prError = "";
        prLoading = repo !== undefined;
        if (repo === undefined) return;

        let cancelled = false;
        getPullRequest(repo)
            .then(all => {
                if (!cancelled) pullRequest = all.find(p => p.pullId === id) ?? null;
            })
            .catch(() => {
                if (!cancelled) prError = "Impossible de récupérer la Pull Request.";
            })
            .finally(() => {
                if (!cancelled) prLoading = false;
            });

        return () => {
            cancelled = true;
        };
    });

    $effect(() => {
        const provider = gitProvider.selected ?? undefined;

        return startPolling(
            () => getReviews(provider),
            (data) => {
                allReviews = data as Review[];
                reviewsLoading = false;
                reviewError = "";
                return true;
            },
            (message) => {
                reviewsLoading = false;
                reviewError = message;
            }
        );
    });

    const formatDate = (date: string) => new Date(date).toLocaleString("fr-FR");
</script>

<div>
    <div class="d-flex justify-content-between align-items-start gap-3 mb-4">
        <div>
            {#if pullRequest}
                <h2 class="mb-1">#{pullRequest.number} - {pullRequest.name}</h2>
                <span class="badge text-bg-success me-2">{pullRequest.action}</span>
                <a href={pullRequest.url} target="_blank" rel="noreferrer">
                    Voir sur la plateforme ↗
                </a>
            {:else}
                <h2 class="mb-1">Pull Request</h2>
                {#if prLoading}
                    <span class="text-body-secondary">Chargement des informations...</span>
                {/if}
            {/if}
        </div>
        <a
                class="btn btn-sm btn-outline-secondary text-nowrap"
                href={repoId ? `#/pull-requests?repo=${repoId}` : "#/repositories"}
        >
            ← Retour
        </a>
    </div>

    {#if prError}
        <div class="alert alert-danger">{prError}</div>
    {:else if !prLoading && !reviewsLoading && !pullRequest}
        <div class="alert alert-secondary">
            Informations introuvables (PR fermée ou fusionnée ?).
        </div>
    {/if}

    {#if reviewError}
        <div class="alert alert-warning">{reviewError}</div>
    {/if}

    {#if reviewsLoading}
        <p>Chargement des reviews...</p>
    {:else if !latest}
        <div class="alert alert-secondary">Aucune review pour cette Pull Request.</div>
    {:else}
        <h5>Dernière review</h5>
        <div class="card p-3 mb-4 shadow-sm">
            <div class="d-flex justify-content-between align-items-start gap-3 mb-2">
                <div class="d-flex flex-wrap gap-2">
                    <ReviewStatusBadge status={latest.status}/>
                    {#if latest.isBlocking}
                        <span class="badge text-bg-danger">Bloquante</span>
                    {/if}
                </div>
                <AnalysisDots analyses={latest.analyses}/>
            </div>

            <p class="small text-body-secondary mb-2">{formatDate(latest.createdAt)}</p>
            <p class="mb-3">{latest.globalComment ?? "Aucun commentaire global."}</p>

            <a class="btn btn-sm btn-primary align-self-start" href="#/reviews/{latest.id}">
                Voir le code commenté →
            </a>
        </div>

        <h5>Historique ({reviews.length})</h5>
        <div class="table-responsive">
            <table class="table table-hover align-middle">
                <thead>
                <tr>
                    <th>Review</th>
                    <th>Date</th>
                    <th>Statut</th>
                    <th>Verdict</th>
                </tr>
                </thead>
                <tbody>
                {#each reviews as review (review.id)}
                    <tr>
                        <td><a href="#/reviews/{review.id}">#{review.id}</a></td>
                        <td>{formatDate(review.createdAt)}</td>
                        <td><ReviewStatusBadge status={review.status}/></td>
                        <td>
                            {#if review.isBlocking}
                                <span class="badge text-bg-danger">Bloquante</span>
                            {:else}
                                —
                            {/if}
                        </td>
                    </tr>
                {/each}
                </tbody>
            </table>
        </div>
    {/if}
</div>