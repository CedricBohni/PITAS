# Exercise 9

## Group 2 – 1

**Cédric Dominique Bohni:** cedricdominique.bohni@student.unisg.ch  
**Rico Städeli:** rico.staedeli@student.unisg.ch

---

## Task 1

The hypermedia overlay given by the taskforce has each jobType assigned to a job category. These categories were
established by grouping similar jobTypes. Originally planned were only 2 categories to make the discovery of all auction
houses for the later easier. But the communication between the groups resulted in 4 different categories: “information”,
“computation”, “entertainment” and “processing”. This created issues regarding the future implementation of the crawler
for the discovery. When looking at the most used categories, then “computation” and “information” are the most popular.
Therefore, groups which normally would rather opt for “entertainment” choose to join the “information” category to have
a discovery network. This left categories “entrainment” and “processing” alone with only 2 organizations each supporting
these categories.
For the decentralization of the discovery the taskforce decided to add new links into the header of each auction house's
GET–auctions–request. These links would contain a URI to the linked auction houses and a category for which category the
auction house offers its services to. For example, an auction would bid on computation auctions and therefore have links
containing computation as its category. Since no auction house should have all links hard coded in a fixed directory,
the links were distributed between the different groups. Each group gains 3 links to the next groups in a circular
pattern. With the group numbers designating how each is sorted. An example would be that group-2-1 has links to
group-2-2, group-3-1 and group-3-2. This shows quickly that this establishes a very circular pattern.

The benefit of having 3 links is that each auction house has 3 other auction houses linking towards it. This means the
probability of no auction house linking to an auction house due to downtime or implementation issues is reduced
drastically. The circular approach is also very easy to understand and required for the designation of who links to who
minimal effort.

The major downside for this is that after the initial discovery of the 3 auction houses a crawler would only find one
new link in each auction house making the crawl not very performant. This becomes obvious when trying to find all
auction houses, you notice that you need to traverse n-4 auction houses, with n being the number of auction houses, in a
breadth first approach, before finding the auction house that is in the queue before you (group-1-2). When scaling this
up looking for a specific auction house will become very inefficient. An optimal scenario with a depth first, even
though the taskforce wanted to approach a breadth first, where you would travers always the furthest way link then we
would need (n-1)/3 links to find all auction houses. But this would require each auction house to sort the links the
same way to know which one is the furthest way. Our graph is therefore not really set up in an efficient breadth first
approach.

## Task 2

For the implementation of the discovery service, we use a crawler approach. Here we will crawl over the 3 links that
each auction house has saved. Created an endpoint for the initialization of the crawl. Here it can be specified if the
crawl should start at our own auction house or at a seedURL provided in the request. Additionally, the request contains
the category for which we crawl. For the implementation of the crawl, we use a List to save the found auction house
links. with every crawl we check if the existing auction house is already contained in the list and then it is added to
it if this is not the case. We then go to the next saved auction house in the list. The crawling ends when we iterated 
through all elements in the list of auction houses.
To implement the actual crawl of a link reuses the implanted subscribe method used for WebSub. Since we need to make a
GET-auctions-request for the subscription we already get the links from set auction house. Additionally, to subscribing
to the auction, we just filter the links for the wished category and send them back to the service. There they will be
compared to the existing ones in the list. The following classes contain the core implementation:
SubscribeToAuctionFeedCrawlerService.java and SubscribeToAuctionFeedWebSubAdapter.java. The initialisation of the crawl
is done via a @Schedule that calls the crawl of all relevant categories every 20 min.

## Task 3

With the implementation of the crawler, we were able to further decentralize the PITAS ecosystem. Now the auction house
directory is no longer needed, and discovery can be done just by communicating between the auction houses via HTTP.
Important in this regard is to still consider the potential drawbacks or awarenesses that come with decentralizing an
ecosystem. With the centralized directory it is easy to add new auction houses since they would just have to add their
link into the directory. But with the decentralization it needs more work to be done. First it requires communication
between the auction houses and the compliance of existing once in the ecosystem to be willing to incorporate a new
auction house. Then it is necessary to add links to auction houses. Now most would have to restart the application for
the changing the links. But restarting is already a bad approach and therefore requires more implementation of each
auction house to add links at runtime. Additionally, it is important to further expand the previous decided hypermedia
overlay when new auction houses join. Therefor a new auction house would have to add the links to the next three and the
previous 3 would have to change their existing links to take the new auction house into account. If this approach is not
done then soon with a larger scale most auction houses have large amounts of auction houses locally saved, which is not
beneficial for decentralization. Already previously mention it also creates the dependency that auction houses are
always available. When enough Auction houses are down then the discovery will not be able to find all since links will
be dead ends. Therefor it takes careful planning and communication to establish a reliable scalable distributed
ecosystem. 
